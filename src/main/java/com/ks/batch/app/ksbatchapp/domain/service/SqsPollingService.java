package com.ks.batch.app.ksbatchapp.domain.service;

import com.ks.batch.app.ksbatchapp.config.SqsConfigurationProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class SqsPollingService {

    private final SqsClient sqsClient;
    private final JobLauncher jobLauncher;
    private final JobRegistry jobRegistry;
    private final SqsConfigurationProperties sqsProps;

    @Scheduled(fixedDelay = 5000)
    public void poll() {
        // プロパティクラスからSQSキュー名を取得する
        // SQSキュー名が設定されていない場合はポーリングをスキップする
        String queueName = sqsProps.getQueueName();
        if (queueName == null || queueName.isBlank()) {
            log.debug("[SQS] queueNameが設定されていません。ポーリングをスキップします。");
            return;
        }

        // SQSキュー名からキューのURL（エンドポイント）を取得する
        // 多くのSQS APIではURLが必要となるため事前に取得しておく
        String queueUrl;
        try {
            queueUrl = sqsClient.getQueueUrl(
                    GetQueueUrlRequest.builder().queueName(queueName).build()
            ).queueUrl();
        } catch (QueueDoesNotExistException qe) {
            log.info("[SQS] キューが存在しません。queueName: {}", queueName);
            return;
        } catch (Exception e) {
            log.error("[SQS] キューURL取得エラー。queueName: {}", queueName, e);
            return;
        }

        // SQSからメッセージを取得するリクエストを構築する
        ReceiveMessageRequest receiveRequest = ReceiveMessageRequest.builder()
                .queueUrl(queueUrl)         // 対象のキューURL（どのキューから取得するかを指定）
                .maxNumberOfMessages(10)    // 1回のAPI呼び出しで最大何件のメッセージを取得するか（1～10件まで指定可能）
                .waitTimeSeconds(10)        // ロングポーリングの待機時間（指定秒数待機し、メッセージがあれば即返却）
                .visibilityTimeout(30)      // メッセージ取得後、他の利用者（別アプリ、自アプリの別インスタンスなど）から一時的に見えなくする時間（秒）※重複受信を防ぐ
                .build();

        // SQSからメッセージを取得する
        List<Message> messages = sqsClient.receiveMessage(receiveRequest).messages();
        if (messages == null || messages.isEmpty()) {
            return; // メッセージがない場合、何もしない
        }

        // メッセージを1件ずつ処理する
        for (Message message : messages) {
            String body = message.body();// SQSメッセージ本体
            String receiptHandle = message.receiptHandle();// メッセージの受信ハンドル（メッセージを特定するための識別子）、受信&削除専用の一時キー※メッセージ削除時に必要
            try {
                // ジョブを取得する
                Job job = jobRegistry.getJob("dbRegisterJob");
                JobParameters params = new JobParametersBuilder()
                        .addString("param", body != null ? body : "")
                        .addString("requestId", UUID.randomUUID().toString()) // 一意性の確保
                        .toJobParameters();
                // ジョブを実行する
                jobLauncher.run(job, params);

                // 正常に起動した場合のみメッセージを削除
                // SQSに「そのメッセージの処理が無事完了したこと」を通知し、キューからメッセージを削除する
                sqsClient.deleteMessage(DeleteMessageRequest.builder()
                        .queueUrl(queueUrl)
                        .receiptHandle(receiptHandle)
                        .build());
                log.info("[SQS] メッセージを処理して削除しました。body={}", body);
            } catch (Exception e) {
                // 処理失敗時は削除せず、可視性タイムアウトでリトライ可能とする
                log.error("[SQS] メッセージの処理に失敗しました。body={}", body, e);
            }
        }
    }
}

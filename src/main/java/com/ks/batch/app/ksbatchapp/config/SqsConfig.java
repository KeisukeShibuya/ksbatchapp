package com.ks.batch.app.ksbatchapp.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;

/**
 * この設定クラスは、{@link SqsClient} のインスタンスを生成するためのBeanを提供します。
 * {@link SqsClient} は、Amazon Simple Queue Service（SQS）とやり取りするために使用されます。
 * このBeanは、SQSサービスへ接続するためのエンドポイント、リージョン、および認証情報を設定します。
 * ローカルのElasticMQエンドポイントを使用し、AWSリージョンやモック認証情報を接続のために設定しています。
 */
@Configuration
@EnableConfigurationProperties(SqsConfigurationProperties.class)
@RequiredArgsConstructor
public class SqsConfig {

    // SQSの設定プロパティを注入
    private final SqsConfigurationProperties sqsConfigurationProperties;

    /**
     * 設定済みの {@link SqsClient} インスタンスをSpring Beanとして提供します。
     * このクライアントはSQSサービスのエンドポイントに接続し、
     * {@link SqsConfigurationProperties} で指定された認証情報およびリージョン情報を使用します。
     *
     * @return 完全に設定された {@link SqsClient} インスタンス
     */
    @Bean
    public SqsClient sqsClient() {
        return SqsClient.builder()
                .endpointOverride(URI.create(sqsConfigurationProperties.getEndpoint()))
                .region(Region.of(sqsConfigurationProperties.getRegion()))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(
                                        sqsConfigurationProperties.getAccessKey()
                                        , sqsConfigurationProperties.getSecretKey()
                                )
                        )
                )
                .build();
    }
}

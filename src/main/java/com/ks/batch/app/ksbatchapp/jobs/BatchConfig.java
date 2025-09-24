package com.ks.batch.app.ksbatchapp.jobs;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.PlatformTransactionManager;

/**
 * Hello, Spring Batch! を行うためのテスト用のクラス
 * Spring Batchのジョブとステップを設定するための構成クラスです。
 * このクラスは、サンプルジョブおよびそれに対応するステップのBeanを定義します。
 * ※この設定は、Spring Batchの基本的な使用例を示すものであり、実際のアプリケーションでは
 * より複雑なジョブフローやステップ処理が必要になる場合があります。
 */
// @Configuration
@SuppressWarnings("unused")
public class BatchConfig {
    @Bean
    public Job sampleJob(JobRepository jobRepository, Step sampleStep) {
        return new JobBuilder("sampleJob", jobRepository)
                .start(sampleStep)
                .build();
    }

    @Bean
    public Step sampleStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("sampleStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {
                    System.out.println("Hello, Spring Batch!");
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }
}

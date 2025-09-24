package com.ks.batch.app.ksbatchapp.jobs;

import com.ks.batch.app.ksbatchapp.domain.repository.SampleItemRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class JobDbRegisterConfig {

    @Bean
    public Step dbRegisterStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               SampleItemRepository sampleItemRepository) {
        return new StepBuilder("dbRegisterStep", jobRepository)
                .tasklet((contribution, chunkContext) -> {

                    // パラメータ取得
                    String param = (String) chunkContext.getStepContext().getJobParameters().get("param");

                    if (param == null || param.isEmpty()) {
                        param = "no param";
                    }

                    sampleItemRepository.save(param);
                    return RepeatStatus.FINISHED;
                }, transactionManager)
                .build();
    }

    @Bean
    public Job dbRegisterJob(JobRepository jobRepository,
                             Step dbRegisterStep) {
        return new JobBuilder("dbRegisterJob", jobRepository)
                .start(dbRegisterStep)
                .build();
    }
}

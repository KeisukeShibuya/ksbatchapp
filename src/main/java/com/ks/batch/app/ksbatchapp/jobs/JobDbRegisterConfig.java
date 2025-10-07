package com.ks.batch.app.ksbatchapp.jobs;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ks.batch.app.ksbatchapp.domain.repository.SampleItemRepository;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class JobDbRegisterConfig {

    private final ObjectMapper objectMapper;

    @Bean
    public Step dbRegisterStep(JobRepository jobRepository,
                               PlatformTransactionManager transactionManager,
                               SampleItemRepository sampleItemRepository) {
        return new StepBuilder("dbRegisterStep", jobRepository)
                .tasklet((_, chunkContext) -> {

                    // パラメータ取得
                    String paramRaw = (String) chunkContext.getStepContext().getJobParameters().get("param");
                    String param;
                    // JSONの場合は"param"フィールドをパース
                    if (paramRaw != null && paramRaw.trim().startsWith("{")) {
                        try {
                            JsonNode jsonNode = objectMapper.readTree(paramRaw);
                            JsonNode paramNode = jsonNode.get("param");
                            param = (paramNode != null && !paramNode.isNull()) ? paramNode.asText() : "no param";
                        } catch (Exception e) {
                            param = "json parse error";
                        }
                    } else if (paramRaw == null || paramRaw.isEmpty()) {
                        param = "no param";
                    } else {
                        param = paramRaw;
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

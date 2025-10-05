package com.ks.batch.app.ksbatchapp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "aws.sqs")
public class SqsConfigurationProperties {
    private String endpoint;
    private String region;
    private String accessKey;
    private String secretKey;
    private String queueName; // ポーリング対象のキュー名
}

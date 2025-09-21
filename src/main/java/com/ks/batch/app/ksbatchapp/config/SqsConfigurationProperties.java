package com.ks.batch.app.ksbatchapp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aws.sqs")
public class SqsConfigurationProperties {
    private String endpoint;
    private String region;
    private String accessKey;
    private String secretKey;
}

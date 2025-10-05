package com.camel.apache.learning.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "app")
public class KafkaFileProperties {

    private FileProperties file;
    private KafkaProperties kafkaFile;

    @Data
    public static class FileProperties {
        private String sourceDirectory;
        private String processedDirectory;
    }

    @Data
    public static class KafkaProperties {
        private String topic;
        private String brokers;
    }
}

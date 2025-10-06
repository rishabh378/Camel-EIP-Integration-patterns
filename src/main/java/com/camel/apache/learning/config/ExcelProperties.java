package com.camel.apache.learning.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.excel")
@Data
public class ExcelProperties {
    private String outputPath;
}

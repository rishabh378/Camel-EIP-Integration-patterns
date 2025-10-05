package com.camel.apache.learning.config;

import lombok.Data;
import org.apache.camel.Configuration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Configuration
@ConfigurationProperties(prefix = "app.excel")
@Data
public class ExcelProperties {
    private String outputPath;
}

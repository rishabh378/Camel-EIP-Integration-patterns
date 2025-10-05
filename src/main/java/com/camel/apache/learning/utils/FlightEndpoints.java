package com.camel.apache.learning.utils;

import com.camel.apache.learning.config.KafkaFileProperties;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.endpoint.StaticEndpointBuilders;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class FlightEndpoints {

    private final KafkaFileProperties properties;

    public String fileUri() {
        return StaticEndpointBuilders
                .file(properties.getFile().getSourceDirectory())
                .move(properties.getFile().getProcessedDirectory())
                .delay(60000)
                .include(".*\\.xlsx$")
                .getRawUri();
    }

    public String kafkaUri() {
        return StaticEndpointBuilders
                .kafka(properties.getKafkaFile().getTopic())
                .brokers(properties.getKafkaFile().getBrokers())
                .getRawUri();
    }
}

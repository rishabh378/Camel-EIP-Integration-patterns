package com.camel.apache.learning.utils;

import com.camel.apache.learning.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EndpointUriBuilder {

    private final AppProperties properties;

    public String kafkaSuccessUri() {
        return "kafka:" + properties.getKafka().getTopic().getSuccess()
                + "?brokers=" + kafkaBrokers();
    }


    public String kafkaDltUri() {
        return "kafka:" + properties.getKafka().getTopic().getDlt()
                + "?brokers=" + kafkaBrokers();
    }


    private String kafkaBrokers() {
        return "localhost:29092";
    }
}

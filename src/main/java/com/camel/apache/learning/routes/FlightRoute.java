package com.camel.apache.learning.routes;

import com.camel.apache.learning.config.AppProperties;
import com.camel.apache.learning.processors.FlightProcessor;
import com.camel.apache.learning.utils.EndpointUriBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.camel.ExchangePattern;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class FlightRoute extends RouteBuilder {
    private final EndpointUriBuilder endpointUriBuilder;
    private final FlightProcessor flightProcessor;
    private final AppProperties properties;

    @Override
    public void configure() throws Exception {
        from("jms:" + properties.getArtemis().getQueueName())
                .routeId("flight-processing-route")
                .log("[configure] Received message from Artemis Body: ${body}")
                .log("[configure] Transforming : ${body}")
                .process(flightProcessor)
                .setExchangePattern(ExchangePattern.InOnly)
                .to(endpointUriBuilder.kafkaSuccessUri())
                .log("[configure] Message Successfully sent to Kafka!!!");
    }
}

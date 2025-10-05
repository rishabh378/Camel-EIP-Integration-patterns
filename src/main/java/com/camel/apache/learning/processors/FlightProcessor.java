package com.camel.apache.learning.processors;

import com.camel.apache.learning.models.FlightDetails;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Slf4j
@Component
public class FlightProcessor implements Processor {

    private final ObjectMapper objectMapper;

    @Override
    public void process(Exchange exchange) throws Exception {
        String msg = exchange.getIn().getBody(String.class);
        log.info("[process] Raw body:{}", msg);

        String payloadData;
        try {
            payloadData = objectMapper.readValue(msg, String.class);
        } catch (Exception e) {
            payloadData = msg;
        }

        log.info("[process] Unescaped JSON String:{}", payloadData);
        FlightDetails flightDetails = objectMapper.readValue(payloadData, FlightDetails.class);

        exchange.getIn().setHeader("kafka.KEY", flightDetails.getFlightNumber());
        exchange.getIn().setBody(objectMapper.writeValueAsString(flightDetails));
    }
}

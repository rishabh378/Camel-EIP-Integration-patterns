package com.camel.apache.learning.routes;

import com.camel.apache.learning.constants.RouteEndpointConstants;
import com.camel.apache.learning.models.Flight;
import com.camel.apache.learning.processors.TransformFlightProcessor;
import com.camel.apache.learning.utils.KafkaEndpointBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.RouteBuilder;

import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

import static org.apache.camel.builder.endpoint.StaticEndpointBuilders.direct;

@Component
@RequiredArgsConstructor
public class TransformFlightRoute extends RouteBuilder {

    private final TransformFlightProcessor processor;
    private final KafkaEndpointBuilder endpointBuilder;

    @Override
    public void configure() {

        from(direct(RouteEndpointConstants.DIRECT_TRANSFORM_FLIGHT))
            .routeId(RouteEndpointConstants.TRANSFORM_FLIGHT_ROUTE_ID)
            .process(processor)
                .log("Transformed flight Duration: ${body.duration}")
                .marshal()
                .json(JsonLibrary.Jackson, Flight.class)
                .to(endpointBuilder.kafkaTransformedUri());
    }
}

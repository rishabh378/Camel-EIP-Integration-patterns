package com.camel.apache.learning.routes;

import com.camel.apache.learning.models.Flight;
import com.camel.apache.learning.processors.FlightExcelProcessor;
import com.camel.apache.learning.utils.FlightEndpoints;
import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.endpoint.EndpointRouteBuilder;
import org.apache.camel.model.dataformat.JsonLibrary;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class FlightFileToKafkaRoute extends EndpointRouteBuilder {

    private final FlightExcelProcessor excelProcessor;
    private final FlightEndpoints flightEndpoints;

    @Override
    public void configure() throws Exception {

        from(flightEndpoints.fileUri())

                .routeId("excel-to-kafka")
                     .log("Picked file: ${header.CamelFileName}")

            .process(excelProcessor)
                .log("File Processing !...")

                .split(body())
                .setHeader("kafka.KEY", simple("${body[flightNumber]}"))
                .marshal()
                .json(JsonLibrary.Jackson, Flight.class)

            .to(flightEndpoints.kafkaUri())
            .log("Pushed flight: ${body}")

        .end();
    }
}

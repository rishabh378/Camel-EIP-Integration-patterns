package com.camel.apache.learning.exceptions;

import com.camel.apache.learning.utils.EndpointUriBuilder;
import lombok.RequiredArgsConstructor;
import org.apache.camel.LoggingLevel;
import org.apache.camel.builder.RouteConfigurationBuilder;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class ExceptionHandlers extends RouteConfigurationBuilder {

    public static final String GLOBAL_CONFIG_ID = "global-error-config";

    @Override
    public void configuration() throws Exception {
        routeConfiguration(GLOBAL_CONFIG_ID)
                .errorHandler(deadLetterChannel("log:dead-letter?level=ERROR")
                        .useOriginalMessage()
                        .maximumRedeliveries(3)
                        .redeliveryDelay(2000)
                        .retryAttemptedLogLevel(LoggingLevel.WARN)
                        .logHandled(true)
                        .log("[configuration] Retries exhausted!.... Send to DLT")
                        .logStackTrace(true));
    }
}

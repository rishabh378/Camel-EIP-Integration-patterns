package com.camel.apache.learning.config;

import jakarta.jms.ConnectionFactory;
import org.apache.activemq.artemis.jms.client.ActiveMQConnectionFactory;
import org.apache.camel.component.jms.JmsComponent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class ActiveMQConfig {
    @Value("${spring.artemis.broker-url}")
    private String brokerUrl;

    @Value("${spring.artemis.username}")
    private String username;

    @Value("${spring.artemis.password}")
    private String password;

    @Bean
    public ConnectionFactory connectionFactory() {
        // Disable HA topology discovery by appending ha=false to the URL if not already present
        String effectiveUrl = brokerUrl.contains("?") ? brokerUrl + "&ha=false" : brokerUrl + "?ha=false";
        ActiveMQConnectionFactory factory = new ActiveMQConnectionFactory(effectiveUrl, username, password);
        // Let Artemis auto-create JMS queues/topics if they don't exist on the broker
//        factory.setAutoCreateJmsQueues(true);
//        factory.setAutoCreateJmsTopics(true);
        // Conservative reconnect/timeouts to fail fast during startup if broker is unavailable
        factory.setRetryInterval(1000);
        factory.setRetryIntervalMultiplier(1.0);
        factory.setReconnectAttempts(0);
        factory.setCallTimeout(10000);
        factory.setConnectionTTL(30000);
        return factory;
    }

    @Bean
    public JmsComponent jmsComponent(ConnectionFactory connectionFactory) {
        JmsComponent jmsComponent = new JmsComponent();
        jmsComponent.setConnectionFactory(connectionFactory);
        return jmsComponent;
    }
}

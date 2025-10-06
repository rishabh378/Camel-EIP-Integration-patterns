package com.camel.apache.learning.config;

import jakarta.annotation.PostConstruct;
import jakarta.jms.Connection;
import jakarta.jms.ConnectionFactory;
import jakarta.jms.JMSException;
import jakarta.jms.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class QueueInitializer {

    @Autowired
    private ConnectionFactory connectionFactory;

    @PostConstruct
    public void initQueue() throws JMSException {
        try (Connection connection = connectionFactory.createConnection();
             Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE)) {
            session.createQueue("flight.queue");
        } catch (Exception ex) {
            // Avoid failing the entire app if broker is temporarily unavailable
            // The route will still attempt to connect when the broker comes up
            System.err.println("[QueueInitializer] Skipping queue creation: " + ex.getMessage());
        }
    }

}

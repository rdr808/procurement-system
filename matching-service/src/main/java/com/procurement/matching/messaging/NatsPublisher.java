package com.procurement.matching.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.nats.client.Connection;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import org.springframework.stereotype.Component;

@Component
public class NatsPublisher {

    private final Connection connection;
    private final ObjectMapper objectMapper;

    public NatsPublisher(Connection connection, ObjectMapper objectMapper) {
        this.connection = connection;
        this.objectMapper = objectMapper;
    }

    public void publish(String subject, Object payload) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(payload);
            connection.publish(subject, jsonPayload.getBytes(StandardCharsets.UTF_8));
            connection.flush(Duration.ofSeconds(1));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize NATS payload", e);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish NATS message", e);
        }
    }
}

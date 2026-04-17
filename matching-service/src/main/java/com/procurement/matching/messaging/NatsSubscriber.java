package com.procurement.matching.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.procurement.matching.dto.RequestEventDto;
import com.procurement.matching.service.MatchingService;
import io.nats.client.Connection;
import io.nats.client.Dispatcher;
import io.nats.client.Message;
import jakarta.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NatsSubscriber {

    private static final Logger log = LoggerFactory.getLogger(NatsSubscriber.class);
    private static final String REQUEST_CREATED_SUBJECT = "procurement.request.created";

    private final Connection connection;
    private final ObjectMapper objectMapper;
    private final MatchingService matchingService;

    @SuppressWarnings("unused")
    private Dispatcher dispatcher;

    public NatsSubscriber(Connection connection, ObjectMapper objectMapper, MatchingService matchingService) {
        this.connection = connection;
        this.objectMapper = objectMapper;
        this.matchingService = matchingService;
    }

    @PostConstruct
    public void subscribe() {
        dispatcher = connection.createDispatcher(this::handleRequestCreatedMessage);
        dispatcher.subscribe(REQUEST_CREATED_SUBJECT);
    }

    private void handleRequestCreatedMessage(Message message) {
        try {
            String payload = new String(message.getData(), StandardCharsets.UTF_8);
            RequestEventDto event = objectMapper.readValue(payload, RequestEventDto.class);
            matchingService.processRequest(event);
        } catch (Exception e) {
            log.error("Failed to process NATS message for subject {}", REQUEST_CREATED_SUBJECT, e);
        }
    }
}

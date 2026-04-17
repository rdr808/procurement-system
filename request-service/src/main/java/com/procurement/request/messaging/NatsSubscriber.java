package com.procurement.request.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.procurement.request.dto.MatchResultDto;
import com.procurement.request.service.RequestService;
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
    private static final String MATCHED_SUBJECT = "procurement.request.matched";

    private final Connection connection;
    private final ObjectMapper objectMapper;
    private final RequestService requestService;

    public NatsSubscriber(Connection connection, ObjectMapper objectMapper, RequestService requestService) {
        this.connection = connection;
        this.objectMapper = objectMapper;
        this.requestService = requestService;
    }

    @PostConstruct
    public void subscribe() {
        Dispatcher dispatcher = connection.createDispatcher(this::handleMatchMessage);
        dispatcher.subscribe(MATCHED_SUBJECT);
    }

    private void handleMatchMessage(Message message) {
        try {
            String payload = new String(message.getData(), StandardCharsets.UTF_8);
            MatchResultDto matchedPayload = objectMapper.readValue(payload, MatchResultDto.class);
            Long requestId = matchedPayload.getRequestId();
            int matchesFound = matchedPayload.getMatchesFound();
            boolean updated = requestService.completeMatching(requestId);
            if (!updated) {
                log.warn("Request {} not found for matched event", requestId);
                return;
            }
            log.info("Request {} matched, {} offers found", requestId, matchesFound);
        } catch (Exception e) {
            log.error("Failed to process NATS message for subject {}", MATCHED_SUBJECT, e);
        }
    }
}

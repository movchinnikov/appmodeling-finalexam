package com.hospital.scheduling.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.scheduling.domain.OutboxEvent;
import com.hospital.scheduling.repo.OutboxEventRepository;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void enqueue(String aggregateType, String eventType, Map<String, Object> payload) {
        try {
            OutboxEvent event =
                    OutboxEvent.builder()
                            .id(UUID.randomUUID())
                            .aggregateType(aggregateType)
                            .eventType(eventType)
                            .payload(objectMapper.writeValueAsString(payload))
                            .createdAt(Instant.now())
                            .build();
            outboxEventRepository.save(event);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Cannot serialize outbox payload", e);
        }
    }
}

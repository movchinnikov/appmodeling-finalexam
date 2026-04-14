package com.example.clinical.service;

import com.example.clinical.domain.entity.OutboxMessage;
import com.example.clinical.domain.repository.OutboxMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxScheduler {

    private final OutboxMessageRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelayString = "3000") // Run every 3 seconds
    @Transactional
    public void processOutboxMessages() {
        List<OutboxMessage> messages = outboxRepository.findAllByOrderByCreatedAtAsc();
        if (messages.isEmpty()) {
            return;
        }

        log.info("Processing {} outbox messages", messages.size());

        for (OutboxMessage message : messages) {
            String topic = "medical-events";
            try {
                kafkaTemplate.send(topic, message.getAggregateId(), message.getPayload());
                log.info("Successfully sent message ID {} to Kafka", message.getId());
                outboxRepository.delete(message);
            } catch (Exception e) {
                log.error("Failed to process outbox message ID {}", message.getId(), e);
                // Stop processing on first error to maintain order, or just configure retries.
                break;
            }
        }
    }
}

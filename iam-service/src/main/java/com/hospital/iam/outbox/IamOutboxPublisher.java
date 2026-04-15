package com.hospital.iam.outbox;

import com.hospital.iam.domain.OutboxEvent;
import com.hospital.iam.repo.OutboxEventRepository;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class IamOutboxPublisher {

    public static final String TOPIC = "iam.user.events";

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(fixedDelayString = "${app.outbox.publish-delay-ms:500}")
    @Transactional
    public void publishPending() {
        List<OutboxEvent> batch = outboxEventRepository.findTop50ByPublishedAtIsNullOrderByCreatedAtAsc();
        for (OutboxEvent event : batch) {
            try {
                kafkaTemplate
                        .send(TOPIC, event.getId().toString(), event.getPayload())
                        .get(10, TimeUnit.SECONDS);
                event.setPublishedAt(Instant.now());
                log.debug("Published outbox event {} to {}", event.getId(), TOPIC);
            } catch (Exception ex) {
                log.warn("Failed to publish outbox {}: {}", event.getId(), ex.getMessage());
            }
        }
    }
}

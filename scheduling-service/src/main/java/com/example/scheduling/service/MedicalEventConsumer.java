package com.example.scheduling.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MedicalEventConsumer {

    @KafkaListener(topics = "medical-events", groupId = "scheduling-group")
    public void consumeEvent(String message) {
        log.info("Received Kafka Event in Scheduling Service: {}", message);
        // Here we could parse the event (e.g., DoctorCreated) and cache the doctor details locally
        // if needed for cross-checking doctor availability before creating appointments.
        // For now, simply logging the asynchronous communication.
    }
}

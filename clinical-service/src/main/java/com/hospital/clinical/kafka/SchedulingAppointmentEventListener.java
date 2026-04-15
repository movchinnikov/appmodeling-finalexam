package com.hospital.clinical.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Demo consumer: in a real system clinical might update dashboards/analytics.
 * Here we only log that scheduling.appointment.events are being consumed.
 */
@Slf4j
@Component
public class SchedulingAppointmentEventListener {

    @KafkaListener(topics = "scheduling.appointment.events")
    public void onSchedulingAppointmentEvent(String payload) {
        log.info("Consumed scheduling.appointment.events ({} bytes)", payload != null ? payload.length() : 0);
    }
}


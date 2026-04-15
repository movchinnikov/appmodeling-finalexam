package com.hospital.scheduling.kafka;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Demo consumer: in a real system scheduling might cache doctor/procedure metadata.
 * Here we only log that clinical.catalog.events are being consumed.
 */
@Slf4j
@Component
public class ClinicalCatalogEventListener {

    @KafkaListener(topics = "clinical.catalog.events")
    public void onClinicalCatalogEvent(String payload) {
        log.info("Consumed clinical.catalog.events ({} bytes)", payload != null ? payload.length() : 0);
    }
}


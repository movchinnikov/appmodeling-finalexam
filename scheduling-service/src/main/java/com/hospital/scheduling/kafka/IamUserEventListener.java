package com.hospital.scheduling.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hospital.scheduling.service.PatientService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class IamUserEventListener {

    private final ObjectMapper objectMapper;
    private final PatientService patientService;

    @KafkaListener(topics = "iam.user.events")
    public void onIamUserEvent(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            String eventType = root.get("eventType").asText();
            String role = root.get("role").asText();
            UUID userId = UUID.fromString(root.get("userId").asText());
            switch (eventType) {
                case "UserCreated":
                    if ("PATIENT".equals(role)) {
                        patientService.ensureFromIam(userId, root.get("email").asText());
                    }
                    break;
                case "UserUpdated":
                    if ("PATIENT".equals(role)) {
                        patientService.updateEmailFromIam(userId, root.get("email").asText());
                    }
                    break;
                case "UserDeleted":
                    if ("PATIENT".equals(role)) {
                        patientService.deleteIfExistsByIam(userId);
                    }
                    break;
                default:
                    log.debug("Ignored IAM event type {}", eventType);
            }
        } catch (Exception ex) {
            log.error("Failed to process IAM user event: {}", ex.getMessage());
        }
    }
}

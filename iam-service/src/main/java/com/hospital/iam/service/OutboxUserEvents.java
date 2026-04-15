package com.hospital.iam.service;

import com.hospital.iam.domain.User;
import com.hospital.iam.outbox.OutboxService;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OutboxUserEvents {

    private final OutboxService outboxService;

    public void userCreated(User user) {
        Map<String, Object> payload = basePayload(user);
        payload.put("eventType", "UserCreated");
        outboxService.enqueue("User", "UserCreated", payload);
    }

    public void userUpdated(User user) {
        Map<String, Object> payload = basePayload(user);
        payload.put("eventType", "UserUpdated");
        outboxService.enqueue("User", "UserUpdated", payload);
    }

    public void userDeleted(UUID userId, String email, String roleTitle) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "UserDeleted");
        payload.put("userId", userId.toString());
        payload.put("email", email);
        payload.put("role", roleTitle);
        outboxService.enqueue("User", "UserDeleted", payload);
    }

    private Map<String, Object> basePayload(User user) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", user.getId().toString());
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole().getTitle());
        return payload;
    }
}

package com.hospital.iam.bootstrap;

import com.hospital.iam.domain.Role;
import com.hospital.iam.domain.User;
import com.hospital.iam.repo.RoleRepository;
import com.hospital.iam.repo.UserRepository;
import com.hospital.iam.service.OutboxUserEvents;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {

    public static final String ADMIN_EMAIL = "admin@hospital.local";
    public static final String ADMIN_PASSWORD = "admin";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OutboxUserEvents outboxUserEvents;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByEmail(ADMIN_EMAIL)) {
            return;
        }
        Role adminRole =
                roleRepository
                        .findByTitle("ADMIN")
                        .orElseThrow(() -> new IllegalStateException("ADMIN role not seeded"));
        User admin =
                User.builder()
                        .id(UUID.randomUUID())
                        .role(adminRole)
                        .name("Administrator")
                        .email(ADMIN_EMAIL)
                        .passwordHash(passwordEncoder.encode(ADMIN_PASSWORD))
                        .build();
        userRepository.save(admin);
        outboxUserEvents.userCreated(admin);
        log.info("Bootstrap admin created: {} / {}", ADMIN_EMAIL, ADMIN_PASSWORD);
    }
}

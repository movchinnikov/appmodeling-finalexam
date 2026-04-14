package com.example.identity;

import com.example.identity.domain.entity.RoleEnum;
import com.example.identity.domain.entity.User;
import com.example.identity.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@SpringBootApplication
public class IdentityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(IdentityServiceApplication.class, args);
    }
}

@Component
@RequiredArgsConstructor
@Slf4j
class DbSeeder {
    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    @EventListener(ApplicationReadyEvent.class)
    public void seed() {
        log.info("HMS Startup: Checking system users...");
        
        repository.findByUsername("admin").ifPresentOrElse(
            admin -> {
                log.info("System user 'admin' found. Re-syncing password and role...");
                admin.setRole(RoleEnum.ADMIN);
                admin.setPassword(passwordEncoder.encode("admin"));
                repository.saveAndFlush(admin);
                log.info("Admin sync DONE.");
            },
            () -> {
                log.info("System user 'admin' NOT found. Creating initial admin...");
                User admin = User.builder()
                        .id(UUID.fromString("00000000-0000-0000-0000-000000000001"))
                        .username("admin")
                        .password(passwordEncoder.encode("admin"))
                        .role(RoleEnum.ADMIN)
                        .build();
                repository.saveAndFlush(admin);
                log.info("Initial admin creation DONE.");
            }
        );

        log.info("---------------------------");
        log.info("DATABASE CONTENT REPORT:");
        repository.findAll().forEach(u -> 
            log.info(">> [{}] (Role: {}, ID: {})", u.getUsername(), u.getRole(), u.getId()));
        log.info("---------------------------");
    }
}

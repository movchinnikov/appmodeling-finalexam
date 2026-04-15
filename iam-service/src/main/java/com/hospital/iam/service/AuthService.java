package com.hospital.iam.service;

import com.hospital.iam.api.BadRequestException;
import com.hospital.iam.auth.JwtService;
import com.hospital.iam.config.JwtProperties;
import com.hospital.iam.domain.Role;
import com.hospital.iam.domain.User;
import com.hospital.iam.dto.LoginRequest;
import com.hospital.iam.dto.LoginResponse;
import com.hospital.iam.dto.RegisterRequest;
import com.hospital.iam.repo.RoleRepository;
import com.hospital.iam.repo.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final OutboxUserEvents outboxUserEvents;

    public LoginResponse login(LoginRequest request) {
        User user =
                userRepository
                        .findByEmail(request.getEmail())
                        .orElseThrow(() -> new BadRequestException("Invalid credentials"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Invalid credentials");
        }
        String token = jwtService.createAccessToken(user);
        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresInMs(jwtProperties.getExpirationMs())
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().getTitle())
                .build();
    }

    @Transactional
    public LoginResponse registerPatient(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        Role patientRole =
                roleRepository
                        .findByTitle("PATIENT")
                        .orElseThrow(() -> new BadRequestException("PATIENT role missing"));
        User user =
                User.builder()
                        .id(UUID.randomUUID())
                        .role(patientRole)
                        .name(request.getName())
                        .email(request.getEmail())
                        .passwordHash(passwordEncoder.encode(request.getPassword()))
                        .dateOfBirth(request.getDateOfBirth())
                        .address(request.getAddress())
                        .build();
        userRepository.save(user);
        outboxUserEvents.userCreated(user);
        String token = jwtService.createAccessToken(user);
        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .expiresInMs(jwtProperties.getExpirationMs())
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole().getTitle())
                .build();
    }
}

package com.hospital.iam.service;

import com.hospital.iam.api.BadRequestException;
import com.hospital.iam.api.ResourceNotFoundException;
import com.hospital.iam.domain.Role;
import com.hospital.iam.domain.User;
import com.hospital.iam.dto.UserRequest;
import com.hospital.iam.dto.UserResponse;
import com.hospital.iam.repo.RoleRepository;
import com.hospital.iam.repo.UserRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final OutboxUserEvents outboxUserEvents;

    public List<UserResponse> list() {
        return userRepository.findAll().stream()
                .map(UserMapper::toResponse)
                .collect(Collectors.toList());
    }

    public UserResponse get(UUID id) {
        return userRepository.findById(id).map(UserMapper::toResponse).orElseThrow(() -> notFound(id));
    }

    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new BadRequestException("Password is required");
        }
        Role role =
                roleRepository
                        .findById(request.getRoleId())
                        .orElseThrow(() -> new BadRequestException("Role not found"));
        User user =
                User.builder()
                        .id(UUID.randomUUID())
                        .role(role)
                        .name(request.getName())
                        .email(request.getEmail())
                        .passwordHash(passwordEncoder.encode(request.getPassword()))
                        .dateOfBirth(request.getDateOfBirth())
                        .address(request.getAddress())
                        .build();
        userRepository.save(user);
        outboxUserEvents.userCreated(user);
        return UserMapper.toResponse(user);
    }

    @Transactional
    public UserResponse update(UUID id, UserRequest request) {
        User user = userRepository.findById(id).orElseThrow(() -> notFound(id));
        if (!user.getEmail().equalsIgnoreCase(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already in use");
        }
        Role role =
                roleRepository
                        .findById(request.getRoleId())
                        .orElseThrow(() -> new BadRequestException("Role not found"));
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setRole(role);
        user.setDateOfBirth(request.getDateOfBirth());
        user.setAddress(request.getAddress());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }
        outboxUserEvents.userUpdated(user);
        return UserMapper.toResponse(user);
    }

    @Transactional
    public void delete(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> notFound(id));
        String email = user.getEmail();
        String roleTitle = user.getRole().getTitle();
        userRepository.delete(user);
        outboxUserEvents.userDeleted(id, email, roleTitle);
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("User not found: " + id);
    }
}

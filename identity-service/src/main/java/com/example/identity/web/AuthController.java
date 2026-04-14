package com.example.identity.web;

import com.example.identity.domain.entity.RoleEnum;
import com.example.identity.domain.entity.User;
import com.example.identity.domain.repository.UserRepository;
import com.example.identity.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/identity/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        log.info("DEBUG: Received RAW Registration Request: {}", request != null ? request.toString() : "NULL");
        log.info("Received registration request for user: [{}], Role: [{}]", request != null ? request.getUsername() : "N/A", request != null ? request.getRole() : "N/A");
        try {
            if (request.getUsername() == null || request.getUsername().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Username cannot be empty"));
            }
            
            if (repository.findByUsername(request.getUsername()).isPresent()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Username already exists"));
            }

            RoleEnum userRole;
            try {
                userRole = (request.getRole() != null) ? RoleEnum.valueOf(request.getRole().toUpperCase()) : RoleEnum.PATIENT;
            } catch (IllegalArgumentException e) {
                userRole = RoleEnum.PATIENT;
            }

            var user = User.builder()
                    .username(request.getUsername())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(userRole)
                    .build();
            
            repository.save(user);
            log.info("Successfully registered user: {}", request.getUsername());
            
            var claims = new HashMap<String, Object>();
            claims.put("role", user.getRole().name());
            
            var jwtToken = jwtService.generateToken(claims, user);
            return ResponseEntity.ok(AuthResponse.builder()
                    .token(jwtToken)
                    .role(user.getRole().name())
                    .build());
        } catch (Exception e) {
            log.error("Registration error for user {}: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.internalServerError().body(Map.of("message", "Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticate(@RequestBody AuthRequest request) {
        log.info("DEBUG: Received RAW Login Request: {}", request != null ? request.toString() : "NULL");
        log.info("Login attempt for user: [{}]. Password length: {}", 
            request != null ? request.getUsername() : "N/A", 
            (request != null && request.getPassword() != null) ? request.getPassword().length() : 0);
            
        try {
            if (request.getUsername() == null || request.getUsername().isBlank()) {
                log.warn("Login rejected: empty username");
                return ResponseEntity.status(401).body(Map.of("message", "Username is required"));
            }

            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
            
            var user = repository.findByUsername(request.getUsername())
                    .orElseThrow(() -> new RuntimeException("User not found after authentication"));
                    
            var claims = new HashMap<String, Object>();
            claims.put("role", user.getRole().name());
            
            var jwtToken = jwtService.generateToken(claims, user);
            log.info("Successful login for user: {}", request.getUsername());
            return ResponseEntity.ok(AuthResponse.builder()
                    .token(jwtToken)
                    .role(user.getRole().name())
                    .build());
        } catch (Exception e) {
            log.error("Login failed for user [{}]: {}", request.getUsername(), e.getMessage());
            return ResponseEntity.status(401).body(Map.of("message", "Invalid username or password"));
        }
    }
}

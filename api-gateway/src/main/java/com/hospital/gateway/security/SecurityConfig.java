package com.hospital.gateway.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final GatewayJwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(GatewayJwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        auth ->
                                auth.requestMatchers(
                                                "/",
                                                "/login",
                                                "/logout",
                                                "/css/**",
                                                "/js/**",
                                                "/vendor/**",
                                                "/graphql",
                                                "/graphiql/**")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.GET, "/register")
                                        .permitAll()
                                        .requestMatchers(HttpMethod.POST, "/register")
                                        .permitAll()
                                        .requestMatchers("/admin/**")
                                        .hasRole("ADMIN")
                                        .requestMatchers("/doctor/**")
                                        .hasAnyRole("DOCTOR", "ADMIN")
                                        // ADMIN included so demos/support match /doctor/** (DOCTOR + ADMIN).
                                        .requestMatchers("/patient/**")
                                        .hasAnyRole("PATIENT", "ADMIN")
                                        .anyRequest()
                                        .authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));
        return http.build();
    }
}

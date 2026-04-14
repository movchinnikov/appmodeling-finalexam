package com.example.gateway.controller;

import com.example.gateway.model.AuthRequest;
import com.example.gateway.model.AuthResponse;
import com.example.gateway.model.RegisterRequest;
import com.example.gateway.security.RequiresRole;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

@Controller
@RequiredArgsConstructor
@Slf4j
public class UiController {

    private final RestTemplate restTemplate;

    @Value("${spring.cloud.gateway.mvc.routes[0].uri:http://identity-service:19081}")
    private String identityServiceUri;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "Hospital Management System");
        return "index";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @PostMapping("/login")
    public String processLogin(
            AuthRequest authRequest,
            HttpServletResponse response,
            Model model
    ) {
        log.info("UI: Login attempt received. Data: {}", authRequest != null ? authRequest.toString() : "NULL");
        try {
            if (authRequest == null || authRequest.getUsername() == null) {
                model.addAttribute("error", "Username is required");
                return "login";
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<AuthRequest> httpEntity = new HttpEntity<>(authRequest, headers);

            String url = identityServiceUri + "/api/identity/auth/login";
            log.info("UI: Calling Identity API at: {}. Payload: {}", url, authRequest.toString());

            ResponseEntity<AuthResponse> apiResponse = restTemplate.postForEntity(
                    url,
                    httpEntity,
                    AuthResponse.class
            );

            if (apiResponse.getStatusCode().is2xxSuccessful() && apiResponse.getBody() != null) {
                AuthResponse auth = apiResponse.getBody();
                addAuthCookies(response, auth.getToken(), auth.getRole(), authRequest.getUsername().trim());
                log.info("UI: Login Successful. Redirecting to home.");
                return "redirect:/";
            }
        } catch (HttpClientErrorException e) {
            log.error("UI: Login Failed (4xx). Status: {}, Body: {}", e.getStatusCode(), e.getResponseBodyAsString());
            model.addAttribute("error", "Invalid username or password");
        } catch (HttpServerErrorException e) {
            log.error("UI: Identity Service Error (5xx). Body: {}", e.getResponseBodyAsString());
            model.addAttribute("error", "Identity Service Internal Error");
        } catch (Exception e) {
            log.error("UI: Unexpected Error during login: {}", e.getMessage(), e);
            model.addAttribute("error", "Service unavailable: " + e.getMessage());
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegister() {
        return "register";
    }

    @PostMapping("/register")
    public String processRegister(
            RegisterRequest regRequest,
            HttpServletResponse response,
            Model model
    ) {
        log.info("UI: Registration attempt received. Data: {}", regRequest != null ? regRequest.toString() : "NULL");
        try {
            if (regRequest == null || regRequest.getUsername() == null) {
                model.addAttribute("error", "Username cannot be empty");
                return "register";
            }
            
            // Normalize role if not set by form
            if (regRequest.getRole() == null || regRequest.getRole().isEmpty()) {
                regRequest.setRole("PATIENT");
            }
            regRequest.setRole(regRequest.getRole().toUpperCase());
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<RegisterRequest> httpEntity = new HttpEntity<>(regRequest, headers);

            String url = identityServiceUri + "/api/identity/auth/register";
            log.info("UI: Calling Identity Register API at: {}. Payload: {}", url, regRequest.toString());

            ResponseEntity<AuthResponse> apiResponse = restTemplate.postForEntity(
                    url,
                    httpEntity,
                    AuthResponse.class
            );

            if (apiResponse.getStatusCode().is2xxSuccessful() && apiResponse.getBody() != null) {
                AuthResponse auth = apiResponse.getBody();
                addAuthCookies(response, auth.getToken(), auth.getRole(), regRequest.getUsername().trim());
                log.info("UI: Registration and Login Successful.");
                return "redirect:/";
            }
        } catch (HttpClientErrorException e) {
            log.error("UI: Registration Failed (4xx). Body: {}", e.getResponseBodyAsString());
            model.addAttribute("error", "Registration failed: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("UI: Unexpected Error during registration: {}", e.getMessage());
            model.addAttribute("error", "Registration service unavailable");
        }
        return "register";
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        clearAuthCookies(response);
        return "redirect:/login";
    }
    
    @GetMapping("/patients")
    @RequiresRole({"ADMIN", "DOCTOR"})
    public String patients(Model model) {
        model.addAttribute("title", "Patients");
        return "patients";
    }
    
    @GetMapping("/doctors")
    @RequiresRole({"ADMIN", "DOCTOR", "PATIENT"})
    public String doctors(Model model) {
        model.addAttribute("title", "Doctors");
        return "doctors";
    }

    @GetMapping("/appointments")
    @RequiresRole({"ADMIN", "DOCTOR", "PATIENT"})
    public String appointments(Model model) {
        model.addAttribute("title", "Appointments");
        return "appointments";
    }

    private void addAuthCookies(HttpServletResponse response, String token, String role, String username) {
        Cookie tokenCookie = new Cookie("JWT_TOKEN", token);
        tokenCookie.setHttpOnly(true);
        tokenCookie.setPath("/");
        response.addCookie(tokenCookie);
        
        Cookie roleCookie = new Cookie("USER_ROLE", role);
        roleCookie.setHttpOnly(true);
        roleCookie.setPath("/");
        response.addCookie(roleCookie);

        Cookie nameCookie = new Cookie("USER_NAME", username);
        nameCookie.setHttpOnly(true);
        nameCookie.setPath("/");
        response.addCookie(nameCookie);
    }

    private void clearAuthCookies(HttpServletResponse response) {
        String[] cookies = {"JWT_TOKEN", "USER_ROLE", "USER_NAME"};
        for (String cName : cookies) {
            Cookie c = new Cookie(cName, null);
            c.setMaxAge(0);
            c.setPath("/");
            response.addCookie(c);
        }
    }
}

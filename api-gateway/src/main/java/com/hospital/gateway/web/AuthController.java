package com.hospital.gateway.web;

import com.hospital.gateway.config.CookieProperties;
import com.hospital.gateway.remote.IamRemoteClient;
import com.hospital.gateway.remote.dto.LoginRequest;
import com.hospital.gateway.remote.dto.LoginResponse;
import com.hospital.gateway.remote.dto.RegisterRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final IamRemoteClient iamRemoteClient;
    private final CookieProperties cookieProperties;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String loginSubmit(
            @RequestParam String email, @RequestParam String password, HttpServletResponse response, Model model) {
        try {
            LoginResponse login = iamRemoteClient.login(new LoginRequest(email, password));
            writeAuthCookie(response, login.getAccessToken());
            return redirectForRole(login.getRole());
        } catch (Exception ex) {
            model.addAttribute("error", "Invalid email or password");
            return "login";
        }
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/register")
    public String registerSubmit(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            HttpServletResponse response,
            Model model) {
        try {
            RegisterRequest req = new RegisterRequest();
            req.setName(name);
            req.setEmail(email);
            req.setPassword(password);
            LoginResponse login = iamRemoteClient.register(req);
            writeAuthCookie(response, login.getAccessToken());
            return redirectForRole(login.getRole());
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletResponse response) {
        ResponseCookie cookie =
                ResponseCookie.from(cookieProperties.getName(), "")
                        .httpOnly(true)
                        .path("/")
                        .maxAge(0)
                        .sameSite("Lax")
                        .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        return "redirect:/";
    }

    private void writeAuthCookie(HttpServletResponse response, String jwt) {
        ResponseCookie cookie =
                ResponseCookie.from(cookieProperties.getName(), jwt)
                        .httpOnly(true)
                        .path("/")
                        .maxAge(Duration.ofSeconds(cookieProperties.getMaxAgeSeconds()))
                        .sameSite("Lax")
                        .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private String redirectForRole(String role) {
        if (role == null) {
            return "redirect:/";
        }
        return switch (role) {
            case "ADMIN" -> "redirect:/admin";
            case "DOCTOR" -> "redirect:/doctor";
            case "PATIENT" -> "redirect:/patient";
            default -> "redirect:/";
        };
    }
}

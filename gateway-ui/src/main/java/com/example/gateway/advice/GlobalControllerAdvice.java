package com.example.gateway.advice;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.client.ResourceAccessException;

import java.util.Arrays;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute
    public void addGlobalAttributes(HttpServletRequest request, Model model) {
        Cookie[] cookies = request.getCookies();
        boolean isLoggedIn = false;
        String userRole = "GUEST";
        String userName = "";

        if (cookies != null) {
            isLoggedIn = Arrays.stream(cookies).anyMatch(c -> "JWT_TOKEN".equals(c.getName()));
            userRole = Arrays.stream(cookies)
                    .filter(c -> "USER_ROLE".equals(c.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .orElse("GUEST");
            userName = Arrays.stream(cookies)
                    .filter(c -> "USER_NAME".equals(c.getName()))
                    .map(Cookie::getValue)
                    .findFirst()
                    .orElse("");
        }

        model.addAttribute("isLoggedIn", isLoggedIn);
        model.addAttribute("userRole", userRole);
        model.addAttribute("userName", userName);
    }

    @ExceptionHandler(ResourceAccessException.class)
    public String handleApiDown(ResourceAccessException e, Model model) {
        model.addAttribute("error", "Backend service is currently unavailable. Please try again later.");
        return "error"; // We should consider creating an error.html or using layout for it
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneralError(Exception e, Model model) {
        model.addAttribute("error", "An unexpected error occurred: " + e.getMessage());
        return "error";
    }
}

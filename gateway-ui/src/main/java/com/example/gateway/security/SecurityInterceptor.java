package com.example.gateway.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public class SecurityInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        RequiresRole requiresRole = handlerMethod.getMethodAnnotation(RequiresRole.class);
        
        // Check if we have JWT_TOKEN cookie
        Cookie[] cookies = request.getCookies();
        boolean hasToken = cookies != null && Arrays.stream(cookies).anyMatch(c -> "JWT_TOKEN".equals(c.getName()));

        // If no token and route is not public (Home, Login, Register are public by not having @RequiresRole)
        // Actually, we should probably check for a public list or just allow if no @RequiresRole
        // Let's assume ANY route with @RequiresRole needs authentication
        if (requiresRole != null && !hasToken) {
            response.sendRedirect("/login");
            return false;
        }

        // If authenticated but no role check required, just proceed (Home page)
        if (requiresRole == null) {
            return true;
        }

        // Authentication is required (hasToken is true here or route is public)
        // Let's enforce authentication for routes with @RequiresRole
        if (!hasToken) {
             response.sendRedirect("/login");
             return false;
        }

        // Role Check
        String userRole = Arrays.stream(cookies)
                .filter(c -> "USER_ROLE".equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse("GUEST");

        Set<String> allowedRoles = Arrays.stream(requiresRole.value()).collect(Collectors.toSet());
        if (!allowedRoles.contains(userRole)) {
            response.sendRedirect("/?error=Access Denied");
            return false;
        }

        return true;
    }
}

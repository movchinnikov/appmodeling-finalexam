package com.hospital.gateway.security;

import lombok.experimental.UtilityClass;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

@UtilityClass
public class CurrentUser {

    public String requireToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getCredentials() == null) {
            throw new AccessDeniedException("Missing bearer token");
        }
        Object credentials = authentication.getCredentials();
        if (!(credentials instanceof String)) {
            throw new AccessDeniedException("Invalid token storage");
        }
        return (String) credentials;
    }
}

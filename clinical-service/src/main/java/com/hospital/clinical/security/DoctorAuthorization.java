package com.hospital.clinical.security;

import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("doctorAuth")
public class DoctorAuthorization {

    public boolean isSelf(Authentication authentication, UUID iamUserId) {
        if (authentication == null || iamUserId == null) {
            return false;
        }
        return authentication.getName().equals(iamUserId.toString());
    }
}

package com.hospital.gateway.remote.dto;

import java.time.LocalDate;
import java.util.UUID;
import lombok.Data;

@Data
public class UserResponse {

    private UUID id;
    private String name;
    private String email;
    private Long roleId;
    private String roleTitle;
    private LocalDate dateOfBirth;
    private String address;
}

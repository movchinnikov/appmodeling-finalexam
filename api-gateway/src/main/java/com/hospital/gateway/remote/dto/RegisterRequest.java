package com.hospital.gateway.remote.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class RegisterRequest {

    private String name;
    private String email;
    private String password;
    private LocalDate dateOfBirth;
    private String address;
}

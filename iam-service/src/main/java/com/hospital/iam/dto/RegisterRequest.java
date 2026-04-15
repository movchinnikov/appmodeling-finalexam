package com.hospital.iam.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank @Size(max = 255) private String name;

    @NotBlank @Email private String email;

    @NotBlank @Size(min = 6, max = 128) private String password;

    private LocalDate dateOfBirth;

    private String address;
}

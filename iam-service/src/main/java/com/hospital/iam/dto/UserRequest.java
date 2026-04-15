package com.hospital.iam.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;

@Data
public class UserRequest {

    @NotBlank @Size(max = 255) private String name;

    @NotBlank @Email private String email;

    /** Plain password when creating or updating user (optional on update). */
    private String password;

    @NotNull private Long roleId;

    private LocalDate dateOfBirth;

    private String address;
}

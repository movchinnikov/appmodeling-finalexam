package com.hospital.gateway.remote.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class UserRequest {

    private String name;
    private String email;
    private String password;
    private Long roleId;
    private LocalDate dateOfBirth;
    private String address;
}

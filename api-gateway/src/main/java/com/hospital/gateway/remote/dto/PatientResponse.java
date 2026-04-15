package com.hospital.gateway.remote.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class PatientResponse {

    private UUID id;
    private UUID iamUserId;
    private String name;
    private String mobile;
    private String email;
    private String address;
    private String username;
}

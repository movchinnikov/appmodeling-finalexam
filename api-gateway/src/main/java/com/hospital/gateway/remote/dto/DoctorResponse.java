package com.hospital.gateway.remote.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class DoctorResponse {

    private UUID id;
    private UUID hospitalId;
    private String hospitalName;
    private UUID iamUserId;
    private String name;
    private String mobile;
    private String email;
    private String address;
    private String username;
    private String specialization;
    private String description;
}

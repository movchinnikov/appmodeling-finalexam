package com.hospital.gateway.remote.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class DoctorRequest {

    private UUID hospitalId;
    private UUID iamUserId;
    private String name;
    private String mobile;
    private String email;
    private String address;
    private String username;
    private String specialization;
    private String description;
}

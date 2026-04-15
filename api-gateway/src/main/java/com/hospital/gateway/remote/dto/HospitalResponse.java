package com.hospital.gateway.remote.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class HospitalResponse {

    private UUID id;
    private String name;
    private String type;
    private String description;
    private String place;
    private String address;
}

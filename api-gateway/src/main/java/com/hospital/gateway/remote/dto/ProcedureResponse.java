package com.hospital.gateway.remote.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class ProcedureResponse {

    private UUID id;
    private String name;
    private String type;
    private String cost;
    private String description;
}

package com.example.identity.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "permissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer permissionId;

    @Column(name = "permission_role_id", nullable = false)
    private Integer permissionRoleId;

    @Column(name = "permission_title", nullable = false)
    private String permissionTitle;

    @Column(name = "permission_module")
    private String permissionModule;

    @Column(name = "permission_description")
    private String permissionDescription;
}

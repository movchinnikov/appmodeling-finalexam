package com.hospital.iam.service;

import com.hospital.iam.api.BadRequestException;
import com.hospital.iam.api.ResourceNotFoundException;
import com.hospital.iam.domain.Permission;
import com.hospital.iam.domain.Role;
import com.hospital.iam.dto.PermissionRequest;
import com.hospital.iam.repo.PermissionRepository;
import com.hospital.iam.repo.RoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PermissionService {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    public List<Permission> list() {
        return permissionRepository.findAll();
    }

    public Permission get(Long id) {
        return permissionRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Permission not found: " + id));
    }

    @Transactional
    public Permission create(PermissionRequest request) {
        Role role =
                roleRepository
                        .findById(request.getRoleId())
                        .orElseThrow(() -> new BadRequestException("Role not found"));
        Permission permission =
                Permission.builder()
                        .role(role)
                        .title(request.getTitle())
                        .module(request.getModule())
                        .description(request.getDescription())
                        .build();
        return permissionRepository.save(permission);
    }

    @Transactional
    public Permission update(Long id, PermissionRequest request) {
        Permission permission = get(id);
        Role role =
                roleRepository
                        .findById(request.getRoleId())
                        .orElseThrow(() -> new BadRequestException("Role not found"));
        permission.setRole(role);
        permission.setTitle(request.getTitle());
        permission.setModule(request.getModule());
        permission.setDescription(request.getDescription());
        return permission;
    }

    @Transactional
    public void delete(Long id) {
        Permission permission = get(id);
        permissionRepository.delete(permission);
    }
}

package com.hospital.iam.service;

import com.hospital.iam.api.BadRequestException;
import com.hospital.iam.api.ResourceNotFoundException;
import com.hospital.iam.domain.Role;
import com.hospital.iam.dto.RoleRequest;
import com.hospital.iam.repo.RoleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    public List<Role> list() {
        return roleRepository.findAll();
    }

    public Role get(Long id) {
        return roleRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Role not found: " + id));
    }

    @Transactional
    public Role create(RoleRequest request) {
        if (roleRepository.findByTitle(request.getTitle()).isPresent()) {
            throw new BadRequestException("Role title already exists");
        }
        Role role =
                Role.builder()
                        .title(request.getTitle().toUpperCase())
                        .description(request.getDescription())
                        .build();
        return roleRepository.save(role);
    }

    @Transactional
    public Role update(Long id, RoleRequest request) {
        Role role = get(id);
        roleRepository
                .findByTitle(request.getTitle())
                .filter(r -> !r.getId().equals(id))
                .ifPresent(
                        r -> {
                            throw new BadRequestException("Role title already exists");
                        });
        role.setTitle(request.getTitle().toUpperCase());
        role.setDescription(request.getDescription());
        return role;
    }

    @Transactional
    public void delete(Long id) {
        Role role = get(id);
        roleRepository.delete(role);
    }
}

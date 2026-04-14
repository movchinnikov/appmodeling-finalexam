package com.example.identity.domain.uow;

import com.example.identity.domain.repository.PermissionRepository;
import com.example.identity.domain.repository.RoleRepository;
import com.example.identity.domain.repository.UserRepository;

public interface IdentityUnitOfWork {
    UserRepository userRepository();
    RoleRepository roleRepository();
    PermissionRepository permissionRepository();
}

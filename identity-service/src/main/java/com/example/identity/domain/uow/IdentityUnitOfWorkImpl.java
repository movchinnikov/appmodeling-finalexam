package com.example.identity.domain.uow;

import com.example.identity.domain.repository.PermissionRepository;
import com.example.identity.domain.repository.RoleRepository;
import com.example.identity.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class IdentityUnitOfWorkImpl implements IdentityUnitOfWork {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public UserRepository userRepository() {
        return userRepository;
    }

    @Override
    public RoleRepository roleRepository() {
        return roleRepository;
    }

    @Override
    public PermissionRepository permissionRepository() {
        return permissionRepository;
    }
}

package com.example.auth.service;

import com.example.auth.entity.Permission;
import com.example.auth.entity.RoleEntity;
import com.example.auth.rbac.Permissions;
import com.example.auth.repository.PermissionRepository;
import com.example.auth.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RbacSeedService {

    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;

    @Transactional
    public void seed() {
        Permission read = permissionRepository.findByCode(Permissions.USER_READ)
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder().code(Permissions.USER_READ).build()));
        Permission write = permissionRepository.findByCode(Permissions.USER_WRITE)
                .orElseGet(() -> permissionRepository.save(
                        Permission.builder().code(Permissions.USER_WRITE).build()));

        roleRepository.findByName("USER").orElseGet(() ->
                roleRepository.save(RoleEntity.builder()
                        .name("USER")
                        .permissions(new HashSet<>())
                        .build()));

        RoleEntity adminRole = roleRepository.findByName("ADMIN")
                .orElseGet(() -> RoleEntity.builder()
                        .name("ADMIN")
                        .permissions(new HashSet<>())
                        .build());
        adminRole.getPermissions().clear();
        adminRole.getPermissions().addAll(Set.of(read, write));
        roleRepository.save(adminRole);
    }
}

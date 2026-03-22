package com.example.auth.bootstrap;

import com.example.auth.service.RbacSeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Seed role + permission (RBAC) trước khi tạo user admin mặc định.
 */
@Component
@RequiredArgsConstructor
@Order(1)
public class RbacDataInitializer implements ApplicationRunner {

    private final RbacSeedService rbacSeedService;

    @Override
    public void run(ApplicationArguments args) {
        rbacSeedService.seed();
    }
}

package com.example.auth.bootstrap;

import com.example.auth.config.AdminBootstrapProperties;
import com.example.auth.entity.RoleEntity;
import com.example.auth.entity.User;
import com.example.auth.repository.RoleRepository;
import com.example.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.admin", name = "enabled", havingValue = "true", matchIfMissing = true)
@Order(2)
public class AdminUserInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminBootstrapProperties adminProperties;

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(adminProperties.getEmail()) || !StringUtils.hasText(adminProperties.getPassword())) {
            log.warn("app.admin: bỏ qua seed admin — thiếu email hoặc password");
            return;
        }
        String email = adminProperties.getEmail().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            log.debug("app.admin: đã có user với email {}, không seed lại", email);
            return;
        }
        RoleEntity adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new IllegalStateException("RBAC: role ADMIN chưa được seed — kiểm tra RbacDataInitializer"));
        String username = adminProperties.getUsername().trim().toLowerCase();
        User admin = User.builder()
                .firstName(adminProperties.getFirstName().trim())
                .lastName(adminProperties.getLastName().trim())
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(adminProperties.getPassword()))
                .role(adminRole)
                .build();
        userRepository.save(admin);
        log.info("app.admin: đã tạo tài khoản ADMIN cho email {}", email);
    }
}

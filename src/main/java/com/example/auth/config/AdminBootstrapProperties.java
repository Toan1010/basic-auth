package com.example.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Khởi tạo user ADMIN mặc định khi chạy app (nếu chưa tồn tại email).
 * Mật khẩu cấu hình là plain text; lưu DB sẽ được {@link org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder} hash.
 */
@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.admin")
public class AdminBootstrapProperties {

    /** Bật/tắt tạo admin lúc startup. */
    private boolean enabled = true;

    /** Email tài khoản admin (duy nhất). */
    private String email = "admin@localhost";

    /** Mật khẩu plain — chỉ dùng để encode bcrypt một lần khi seed. */
    private String password = "ChangeMeOnFirstRun!";

    private String firstName = "Admin";

    private String lastName = "User";

    /** Username duy nhất (thường lowercase). */
    private String username = "admin";
}

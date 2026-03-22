package com.example.auth.rbac;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Mã quyền RBAC (lưu trong bảng {@code permissions}, map vào {@link org.springframework.security.core.GrantedAuthority}).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class Permissions {

    /** Xem danh sách / chi tiết user */
    public static final String USER_READ = "USER_READ";

    /** Tạo / sửa / xóa user */
    public static final String USER_WRITE = "USER_WRITE";
}

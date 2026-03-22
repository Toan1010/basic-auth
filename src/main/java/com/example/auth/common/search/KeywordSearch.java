package com.example.auth.common.search;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Khai báo entity và các cột dùng cho tìm kiếm keyword (LIKE, OR, không phân biệt hoa thường).
 * <p>
 * Gắn lên method service; {@link KeywordSearchAspect} sẽ validate path cột và set context cho
 * {@link KeywordSearchSupport}. Chỉ cần sửa {@link #fields()} khi muốn đổi cột search.
 */
@Documented
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface KeywordSearch {

    /** Entity JPA (root) tương ứng. */
    Class<?> entity();

    /**
     * Thuộc tính entity để tìm (có thể path lồng, ví dụ {@code address.city}).
     * Kiểu phải map được sang chuỗi (String, enum, số sẽ được so sánh dạng string).
     */
    String[] fields();
}

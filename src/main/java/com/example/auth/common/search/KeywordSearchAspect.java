package com.example.auth.common.search;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;

/**
 * 1) Validate các path trong {@link KeywordSearch#fields()} tồn tại trên entity (hỗ trợ path lồng).<br>
 * 2) Set {@link KeywordSearchContext} trong suốt lần gọi method (để {@link KeywordSearchSupport} đọc metadata).
 */
@Aspect
@Component
public class KeywordSearchAspect {

    @Around("@annotation(keywordSearch)")
    public Object aroundKeywordSearch(ProceedingJoinPoint pjp, KeywordSearch keywordSearch) throws Throwable {
        validateFieldPaths(keywordSearch.entity(), keywordSearch.fields());
        KeywordSearchContext.set(keywordSearch);
        try {
            return pjp.proceed();
        } finally {
            KeywordSearchContext.clear();
        }
    }

    private void validateFieldPaths(Class<?> rootEntity, String[] fields) {
        if (fields == null || fields.length == 0) {
            throw new IllegalArgumentException("@KeywordSearch.fields không được rỗng");
        }
        int n = 0;
        for (String path : fields) {
            if (!StringUtils.hasText(path)) {
                continue;
            }
            n++;
            validatePath(rootEntity, path.trim());
        }
        if (n == 0) {
            throw new IllegalArgumentException("@KeywordSearch.fields phải có ít nhất một cột không rỗng");
        }
    }

    private void validatePath(Class<?> current, String path) {
        String[] segments = path.split("\\.");
        Class<?> type = current;
        for (String segment : segments) {
            Field f = findDeclaredField(type, segment);
            if (f == null) {
                throw new IllegalArgumentException(
                        "Trường search không hợp lệ: \"" + path + "\" — không có \"" + segment + "\" trên "
                                + type.getName());
            }
            type = unwrapFieldType(f);
        }
    }

    private static Field findDeclaredField(Class<?> type, String name) {
        Class<?> c = type;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        return null;
    }

    private static Class<?> unwrapFieldType(Field f) {
        return f.getType();
    }
}

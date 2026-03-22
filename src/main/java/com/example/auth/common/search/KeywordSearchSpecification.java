package com.example.auth.common.search;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Specification dùng chung: keyword khớp một trong các cột (OR), LIKE, không phân biệt hoa thường.
 */
public final class KeywordSearchSpecification {

    private KeywordSearchSpecification() {
    }

    public static <T> Specification<T> anyFieldContainsIgnoreCase(String keyword, String... fields) {
        if (!StringUtils.hasText(keyword) || fields == null || fields.length == 0) {
            return (root, query, cb) -> cb.conjunction();
        }
        String trimmed = keyword.trim();
        String escaped = escapeLikePattern(trimmed);
        String pattern = "%" + escaped + "%";
        char esc = '\\';

        return (Root<T> root, jakarta.persistence.criteria.CriteriaQuery<?> query,
                jakarta.persistence.criteria.CriteriaBuilder cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            for (String field : fields) {
                if (!StringUtils.hasText(field)) {
                    continue;
                }
                Path<?> path = resolvePath(root, field.trim());
                Expression<String> asString = path.as(String.class);
                Expression<String> coalesced = cb.coalesce(asString, cb.literal(""));
                predicates.add(cb.like(cb.lower(coalesced), pattern.toLowerCase(), esc));
            }
            if (predicates.isEmpty()) {
                return cb.conjunction();
            }
            return cb.or(predicates.toArray(Predicate[]::new));
        };
    }

    private static String escapeLikePattern(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    private static <T> Path<?> resolvePath(Root<T> root, String path) {
        String[] parts = path.split("\\.");
        Path<?> p = root;
        for (String part : parts) {
            p = p.get(part);
        }
        return p;
    }
}

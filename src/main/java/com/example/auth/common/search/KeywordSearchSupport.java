package com.example.auth.common.search;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * Gọi từ method service đã gắn {@link KeywordSearch}. Khi {@code search} có nội dung,
 * dùng các cột khai báo trên annotation; khi rỗng thì gọi {@code findAllWithoutSearch}.
 */
@Component
public class KeywordSearchSupport {

    public <T> Page<T> findAllOrSearch(
            JpaSpecificationExecutor<T> repository,
            Supplier<Page<T>> findAllWithoutSearch,
            Pageable pageable,
            String search,
            Class<T> entityClass
    ) {
        if (!StringUtils.hasText(search)) {
            return findAllWithoutSearch.get();
        }
        KeywordSearch meta = KeywordSearchContext.requireCurrent();
        if (!meta.entity().equals(entityClass)) {
            throw new IllegalArgumentException(
                    "entityClass không khớp @KeywordSearch.entity: " + entityClass.getName());
        }
        Specification<T> spec = KeywordSearchSpecification.anyFieldContainsIgnoreCase(
                search.trim(), meta.fields());
        return repository.findAll(spec, pageable);
    }
}

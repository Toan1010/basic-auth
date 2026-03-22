package com.example.auth.common.search;

/**
 * Giữ metadata {@link KeywordSearch} trong lúc method được aspect bọc (chỉ dùng nội bộ).
 */
final class KeywordSearchContext {

    private static final ThreadLocal<KeywordSearch> HOLDER = new ThreadLocal<>();

    private KeywordSearchContext() {
    }

    static void set(KeywordSearch keywordSearch) {
        HOLDER.set(keywordSearch);
    }

    static KeywordSearch requireCurrent() {
        KeywordSearch ks = HOLDER.get();
        if (ks == null) {
            throw new IllegalStateException(
                    "Không có @KeywordSearch context — chỉ gọi KeywordSearchSupport từ method có @KeywordSearch");
        }
        return ks;
    }

    static void clear() {
        HOLDER.remove();
    }
}

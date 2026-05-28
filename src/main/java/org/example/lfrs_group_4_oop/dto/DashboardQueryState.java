package org.example.lfrs_group_4_oop.dto;

/**
 * Immutable frontend dashboard filter and paging state.
 */
public record DashboardQueryState(
        String keyword,
        String status,
        Integer categoryId,
        Integer year,
        Integer month,
        Integer reporterId,
        int page,
        int size) {

    public ItemSearchCriteria toCriteria() {
        return new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId);
    }

    public String toCacheKey() {
        return "%s|%s|%s|%s|%s|%s|%d|%d".formatted(
                normalize(keyword),
                normalize(status),
                categoryId,
                year,
                month,
                reporterId,
                page,
                size);
    }

    public String toFilterCacheKey() {
        return "%s|%s|%s|%s|%s|%s".formatted(
                normalize(keyword),
                normalize(status),
                categoryId,
                year,
                month,
                reporterId);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}

package org.example.lfrs_group_4_oop.feature.reporting.api.dto;

import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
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
        String location,
        int page,
        int size) {

    public ItemSearchCriteria toCriteria() {
        return new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, location);
    }

    public String toCacheKey() {
        return "%s|%s|%s|%s|%s|%s|%s|%d|%d".formatted(
                normalize(keyword),
                normalize(status),
                categoryId,
                year,
                month,
                reporterId,
                normalize(location),
                page,
                size);
    }

    public String toFilterCacheKey() {
        return "%s|%s|%s|%s|%s|%s|%s".formatted(
                normalize(keyword),
                normalize(status),
                categoryId,
                year,
                month,
                reporterId,
                normalize(location));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}

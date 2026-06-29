package org.example.lfrs_group_4_oop.feature.items.api.dto;

import java.util.List;

/**
 * Generic response envelope for backend-side paginated list endpoints.
 */
public record PaginatedResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalItems,
        int totalPages,
        boolean hasNext,
        boolean hasPrevious) {

    public static <T> PaginatedResponse<T> of(List<T> items, int page, int size, long totalItems) {
        int totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / size);
        return new PaginatedResponse<>(
                items,
                page,
                size,
                totalItems,
                totalPages,
                page < totalPages,
                page > 1);
    }
}

package org.example.lfrs_group_4_oop.feature.items.api.dto;

/**
 * Immutable filter set for item search and count queries.
 */
public record ItemSearchCriteria(
        String keyword,
        String status,
        Integer categoryId,
        Integer year,
        Integer month,
        Integer reporterId,
        String location) {
}

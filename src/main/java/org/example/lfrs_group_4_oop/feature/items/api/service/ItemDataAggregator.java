package org.example.lfrs_group_4_oop.feature.items.api.service;

import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Ensuring that the UI layer receives descriptive names instead of raw IDs.
 */
@Service
public class ItemDataAggregator {

    private final CategoryRepository categoryRepository;

    public ItemDataAggregator(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * @param item The item entity to convert.
     * @return A UI-ready DTO.
     */
    public ItemDisplayDto aggregate(Item item) {
        if (item == null) return null;

        String categoryName = "Uncategorized";
        if (item.getCategoryId() != null) {
            Category category = categoryRepository.findById(item.getCategoryId());
            if (category != null) {
                categoryName = category.getCategoryName();
            }
        }

        return new ItemDisplayDto.Builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imagePath(item.getImagePath())
                .categoryName(categoryName)
                .status(item.getStatus())
                .location(item.getLocation())
                .rawDate(item.getDateReported())
                .reporterName(item.getReporterName())
                .build();
    }

    /**
     * @param items The list of item entities.
     * @return A list of UI-ready DTOs.
     */
    public List<ItemDisplayDto> aggregateList(List<Item> items) {
        if (items == null || items.isEmpty()) return new ArrayList<>();

        Map<Integer, String> categoryMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getCategoryName));

        return items.stream()
                .map(item -> {
                    String categoryName = categoryMap.getOrDefault(item.getCategoryId(), "Uncategorized");
                    return new ItemDisplayDto.Builder()
                            .id(item.getId())
                            .title(item.getTitle())
                            .description(item.getDescription())
                            .imagePath(item.getImagePath())
                            .categoryName(categoryName)
                            .status(item.getStatus())
                            .location(item.getLocation())
                            .rawDate(item.getDateReported())
                            .reporterName(item.getReporterName())
                            .build();
                })
                .toList();
    }
}

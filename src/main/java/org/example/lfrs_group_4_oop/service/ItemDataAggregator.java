package org.example.lfrs_group_4_oop.service;

import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Ensuring that the UI layer receives descriptive names instead of raw IDs.
 */
public class ItemDataAggregator {

    private final CategoryRepository categoryRepository;

    /**
     * @param categoryRepository Repository to fetch category details.
     */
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

        return new ItemDisplayDto(
                item.getId(),
                item.getTitle(),
                item.getDescription(),
                item.getImagePath(),
                categoryName,
                item.getStatus(),
                item.getLocation(),
                item.getDateReported()
        );
    }

    /**
     * @param items The list of item entities.
     * @return A list of UI-ready DTOs.
     */
    public List<ItemDisplayDto> aggregateList(List<Item> items) {
        if (items == null || items.isEmpty()) return new ArrayList<>();

        // Fetch all categories once to build a lookup map (Optimization)
        Map<Integer, String> categoryMap = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(Category::getId, Category::getCategoryName));

        return items.stream()
                .map(item -> {
                    String categoryName = categoryMap.getOrDefault(item.getCategoryId(), "Uncategorized");
                    return new ItemDisplayDto(
                            item.getId(),
                            item.getTitle(),
                            item.getDescription(),
                            item.getImagePath(),
                            categoryName,
                            item.getStatus(),
                            item.getLocation(),
                            item.getDateReported()
                    );
                })
                .toList();
    }
}

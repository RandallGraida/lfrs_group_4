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
 * Service for aggregating raw entity data into UI-ready DTOs.
 * 
 * <p>This aggregator handles the mapping between items and their categories,
 * ensuring that the UI layer receives descriptive names instead of raw IDs.</p>
 */
public class ItemDataAggregator {

    private final CategoryRepository categoryRepository;

    /**
     * Constructs a new aggregator with the required repositories.
     * 
     * @param categoryRepository Repository to fetch category details.
     */
    public ItemDataAggregator(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /**
     * Aggregates a single Item entity into an ItemDisplayDto.
     * 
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
                item.getDescription(),
                categoryName,
                item.getStatus(),
                item.getLocation(),
                item.getDateReported()
        );
    }

    /**
     * Aggregates a list of Item entities into a list of ItemDisplayDtos.
     * 
     * <p>Optimizes mapping by pre-fetching categories to avoid N+1 query issues
     * in the repository layer.</p>
     * 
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
                            item.getDescription(),
                            categoryName,
                            item.getStatus(),
                            item.getLocation(),
                            item.getDateReported()
                    );
                })
                .collect(Collectors.toList());
    }
}

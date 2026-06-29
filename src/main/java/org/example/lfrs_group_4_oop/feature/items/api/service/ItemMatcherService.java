package org.example.lfrs_group_4_oop.feature.items.api.service;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for matching lost items with found items based on description and category.
 */
@Service
public class ItemMatcherService {

    private final ItemRepository itemRepository;

    public ItemMatcherService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    /**
     * Finds potential matches for a lost item among the found items.
     *
     * @param lostItem The lost item to find matches for.
     * @return A list of potential matching found items.
     */
    public List<Item> findMatches(Item lostItem) {
        if (lostItem == null || !ItemModel.STATUS_LOST.equalsIgnoreCase(lostItem.getStatus())) {
            return new ArrayList<>();
        }

        List<Item> foundItems = itemRepository.findByStatus(ItemModel.STATUS_FOUND).stream()
                .toList();

        return foundItems.stream()
                .filter(foundItem -> isPotentialMatch(lostItem, foundItem))
                .toList();
    }

    /**
     * Basic matching logic based on category and description keywords.
     */
    private boolean isPotentialMatch(Item lost, Item found) {
        if (lost.getCategoryId() != null && found.getCategoryId() != null && !lost.getCategoryId().equals(found.getCategoryId())) {
            return false;
        }

        String[] lostWords = lost.getDescription().toLowerCase().split("\\s+");
        String foundDesc = found.getDescription().toLowerCase();

        for (String word : lostWords) {
            if (word.length() > 3 && foundDesc.contains(word)) {
                return true;
            }
        }

        return false;
    }
}

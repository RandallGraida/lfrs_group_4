package org.example.lfrs_group_4_oop.feature.items.api.service;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class ItemMatcherServiceTest {

    @Mock
    private ItemRepository itemRepository;

    private ItemMatcherService itemMatcherService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        itemMatcherService = new ItemMatcherService(itemRepository);
    }

    @Test
    void findMatches_PerfectMatch_ReturnsMatch() {
        Item lostItem = createItem("iPhone", 1, ItemModel.STATUS_LOST);
        Item foundItem = createItem("iPhone", 1, ItemModel.STATUS_FOUND);

        when(itemRepository.findByStatus(ItemModel.STATUS_FOUND)).thenReturn(List.of(foundItem));

        List<Item> matches = itemMatcherService.findMatches(lostItem);

        assertEquals(1, matches.size());
        assertEquals(foundItem, matches.get(0));
    }

    @Test
    void findMatches_FuzzyMatch_ReturnsMatch() {
        Item lostItem = createItem("Blue Wallet", 1, ItemModel.STATUS_LOST);
        Item foundItem = createItem("Navy Wallet", 1, ItemModel.STATUS_FOUND);

        when(itemRepository.findByStatus(ItemModel.STATUS_FOUND)).thenReturn(List.of(foundItem));

        List<Item> matches = itemMatcherService.findMatches(lostItem);

        assertEquals(1, matches.size());
        assertTrue(matches.contains(foundItem));
    }

    @Test
    void findMatches_DifferentCategory_ReturnsNoMatch() {
        Item lostItem = createItem("Keys", 1, ItemModel.STATUS_LOST);
        Item foundItem = createItem("Keys", 2, ItemModel.STATUS_FOUND);

        when(itemRepository.findByStatus(ItemModel.STATUS_FOUND)).thenReturn(List.of(foundItem));

        List<Item> matches = itemMatcherService.findMatches(lostItem);

        assertTrue(matches.isEmpty());
    }

    @Test
    void findMatches_DifferentKeywords_ReturnsNoMatch() {
        Item lostItem = createItem("Red Umbrella", 1, ItemModel.STATUS_LOST);
        Item foundItem = createItem("Blue Backpack", 1, ItemModel.STATUS_FOUND);

        when(itemRepository.findByStatus(ItemModel.STATUS_FOUND)).thenReturn(List.of(foundItem));

        List<Item> matches = itemMatcherService.findMatches(lostItem);

        assertTrue(matches.isEmpty());
    }

    @Test
    void findMatches_EmptyResults_ReturnsEmptyList() {
        Item lostItem = createItem("iPhone", 1, ItemModel.STATUS_LOST);
        when(itemRepository.findByStatus(ItemModel.STATUS_FOUND)).thenReturn(List.of());

        List<Item> matches = itemMatcherService.findMatches(lostItem);

        assertTrue(matches.isEmpty());
    }

    @Test
    void findMatches_NonLostItem_ReturnsEmptyList() {
        Item foundItemAsSource = createItem("iPhone", 1, ItemModel.STATUS_FOUND);
        
        List<Item> matches = itemMatcherService.findMatches(foundItemAsSource);

        assertTrue(matches.isEmpty());
    }

    private Item createItem(String description, Integer categoryId, String status) {
        Item item = new Item();
        item.setDescription(description);
        item.setCategoryId(categoryId);
        item.setStatus(status);
        return item;
    }
}

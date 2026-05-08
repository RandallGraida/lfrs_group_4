package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ItemModelTest {

    private ItemRepository itemRepository;
    private CategoryRepository categoryRepository;
    private ItemModel itemModel;

    @BeforeEach
    public void setUp() {
        itemRepository = mock(ItemRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        itemModel = new ItemModel(itemRepository, categoryRepository);
    }

    @Test
    public void testValidateDescription() {
        assertDoesNotThrow(() -> itemModel.validateDescription("Valid description"));
        assertThrows(ValidationException.class, () -> itemModel.validateDescription(null));
        assertThrows(ValidationException.class, () -> itemModel.validateDescription(""));
        assertThrows(ValidationException.class, () -> itemModel.validateDescription("   "));
    }

    @Test
    public void testValidateReportDate() {
        assertDoesNotThrow(() -> itemModel.validateReportDate(LocalDateTime.now()));
        assertDoesNotThrow(() -> itemModel.validateReportDate(LocalDateTime.now().minusDays(1)));
        assertThrows(ValidationException.class, () -> itemModel.validateReportDate(LocalDateTime.now().plusDays(1)));
        assertThrows(ValidationException.class, () -> itemModel.validateReportDate(null));
    }

    @Test
    public void testCanTransitionToClaimed() {
        assertTrue(itemModel.canTransitionToClaimed(ItemModel.STATUS_FOUND));
        assertFalse(itemModel.canTransitionToClaimed(ItemModel.STATUS_LOST));
        assertFalse(itemModel.canTransitionToClaimed(ItemModel.STATUS_CLAIMED));
    }

    @Test
    public void testTransitionStatus() {
        Item item = new Item();
        item.setId(1);
        item.setStatus(ItemModel.STATUS_FOUND);

        assertDoesNotThrow(() -> itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED));
        assertEquals(ItemModel.STATUS_CLAIMED, item.getStatus());
        verify(itemRepository).updateStatus(1, ItemModel.STATUS_CLAIMED);

        item.setStatus(ItemModel.STATUS_LOST);
        assertThrows(InvalidWorkflowException.class, () -> itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED));
        assertEquals(ItemModel.STATUS_LOST, item.getStatus());

        assertDoesNotThrow(() -> itemModel.transitionStatus(item, ItemModel.STATUS_FOUND));
        assertEquals(ItemModel.STATUS_FOUND, item.getStatus());
        verify(itemRepository).updateStatus(1, ItemModel.STATUS_FOUND);
    }

    @Test
    public void testRegisterItemWithInvalidCategory() {
        Item item = new Item();
        item.setDescription("Test Item");
        item.setDateReported(LocalDateTime.now());
        item.setCategoryId(99);

        when(categoryRepository.findById(99)).thenReturn(null);

        assertThrows(ValidationException.class, () -> itemModel.registerItem(item));
        verify(itemRepository, never()).save(any());
    }

    @Test
    public void testRegisterItemSuccess() {
        Item item = new Item();
        item.setDescription("Test Item");
        item.setDateReported(LocalDateTime.now());
        item.setCategoryId(1);

        when(categoryRepository.findById(1)).thenReturn(mock(org.example.lfrs_group_4_oop.entity.Category.class));

        assertDoesNotThrow(() -> itemModel.registerItem(item));
        verify(itemRepository).save(item);
    }
}

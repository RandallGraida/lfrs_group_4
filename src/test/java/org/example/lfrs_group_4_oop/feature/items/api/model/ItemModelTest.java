package org.example.lfrs_group_4_oop.feature.items.api.model;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ItemModel} focusing on business rule enforcement.
 * 
 * <p>These tests use Mockito to isolate the model logic from the database 
 * persistence layer, ensuring that validation rules and status transitions 
 * behave correctly under various scenarios.</p>
 */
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

    /**
     * Verifies that the model correctly delegates description validation.
     */
    @Test
    public void testValidateDescription() {
        assertDoesNotThrow(() -> itemModel.validateDescription("Valid description"));
        assertThrows(ValidationException.class, () -> itemModel.validateDescription(null));
        assertThrows(ValidationException.class, () -> itemModel.validateDescription(""));
        assertThrows(ValidationException.class, () -> itemModel.validateDescription("   "));
    }

    /**
     * Verifies that future-date prevention logic is correctly enforced.
     */
    @Test
    public void testValidateReportDate() {
        assertDoesNotThrow(() -> itemModel.validateReportDate(LocalDateTime.now()));
        assertDoesNotThrow(() -> itemModel.validateReportDate(LocalDateTime.now().minusDays(1)));
        assertThrows(ValidationException.class, () -> itemModel.validateReportDate(LocalDateTime.now().plusDays(2)));
        assertThrows(ValidationException.class, () -> itemModel.validateReportDate(null));
    }

    /**
     * Verifies the logical check for "Claimed" status transitions.
     */
    @Test
    public void testCanTransitionToClaimed() {
        assertTrue(itemModel.canTransitionToClaimed(ItemModel.STATUS_FOUND));
        assertFalse(itemModel.canTransitionToClaimed(ItemModel.STATUS_LOST));
        assertFalse(itemModel.canTransitionToClaimed(ItemModel.STATUS_CLAIMED));
    }

    /**
     * Verifies that status transitions are persisted only when valid.
     */
    @Test
    public void testTransitionStatus() {
        Item item = new Item();
        item.setId(1);
        item.setStatus(ItemModel.STATUS_FOUND);

        // Valid transition
        assertDoesNotThrow(() -> itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED));
        assertEquals(ItemModel.STATUS_CLAIMED, item.getStatus());
        verify(itemRepository).updateStatus(1, ItemModel.STATUS_CLAIMED);

        // Invalid transition: Lost -> Claimed
        item.setStatus(ItemModel.STATUS_LOST);
        assertThrows(InvalidWorkflowException.class, () -> itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED));
        assertEquals(ItemModel.STATUS_LOST, item.getStatus());

        // Valid transition: Lost -> Found
        assertDoesNotThrow(() -> itemModel.transitionStatus(item, ItemModel.STATUS_FOUND));
        assertEquals(ItemModel.STATUS_FOUND, item.getStatus());
        verify(itemRepository).updateStatus(1, ItemModel.STATUS_FOUND);
    }

    /**
     * Verifies that item registration fails if the linked category is invalid.
     */
    @Test
    public void testRegisterItemWithInvalidCategory() {
        Item item = new Item();
        item.setTitle("Test Title");
        item.setDescription("Test Item");
        item.setDateReported(LocalDateTime.now());
        item.setCategoryId(99);

        // Mock category repository to return null (not found)
        when(categoryRepository.findById(99)).thenReturn(null);

        assertThrows(ValidationException.class, () -> itemModel.registerItem(item));
        verify(itemRepository, never()).save(any());
    }

    /**
     * Verifies successful item registration when all business rules are met.
     */
    @Test
    public void testRegisterItemSuccess() {
        Item item = new Item();
        item.setTitle("Test Title");
        item.setDescription("Test Item");
        item.setDateReported(LocalDateTime.now());
        item.setCategoryId(1);

        // Mock category existence check
        when(categoryRepository.findById(1)).thenReturn(mock(org.example.lfrs_group_4_oop.feature.items.api.domain.Category.class));

        assertDoesNotThrow(() -> itemModel.registerItem(item));
        verify(itemRepository).save(item);
    }
}

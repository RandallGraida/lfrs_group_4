package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ItemModelTest {

    private final ItemModel itemModel = new ItemModel();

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
        item.setStatus(ItemModel.STATUS_FOUND);

        assertDoesNotThrow(() -> itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED));
        assertEquals(ItemModel.STATUS_CLAIMED, item.getStatus());

        item.setStatus(ItemModel.STATUS_LOST);
        assertThrows(InvalidWorkflowException.class, () -> itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED));
        assertEquals(ItemModel.STATUS_LOST, item.getStatus());

        assertDoesNotThrow(() -> itemModel.transitionStatus(item, ItemModel.STATUS_FOUND));
        assertEquals(ItemModel.STATUS_FOUND, item.getStatus());
    }
}

package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.validator.ItemValidator;
import java.time.LocalDateTime;

/**
 * Handles business logic and validation for Items.
 */
public class ItemModel extends BaseModel {

    public static final String STATUS_FOUND = "Found";
    public static final String STATUS_LOST = "Lost";
    public static final String STATUS_CLAIMED = "Claimed";

    /**
     * Validates an item description.
     */
    public void validateDescription(String description) {
        ItemValidator.validateDescription(description);
    }

    /**
     * Validates a report date.
     */
    public void validateReportDate(LocalDateTime date) {
        ItemValidator.validateReportDate(date);
    }

    /**
     * Checks if an item can transition to "Claimed" status.
     * Only allow transition to "Claimed" if current status is "Found".
     */
    public boolean canTransitionToClaimed(String currentStatus) {
        return STATUS_FOUND.equalsIgnoreCase(currentStatus);
    }

    /**
     * Safely updates an item's status if rules are met.
     */
    public void transitionStatus(Item item, String newStatus) {
        if (item == null || newStatus == null) return;

        if (STATUS_CLAIMED.equalsIgnoreCase(newStatus)) {
            if (!canTransitionToClaimed(item.getStatus())) {
                throw new InvalidWorkflowException("Cannot mark item as Claimed unless its status is Found.");
            }
        }

        item.setStatus(newStatus);
    }
}

package org.example.lfrs_group_4_oop.feature.items.api.model;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.validation.ItemValidator;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Service-layer model for managing the lifecycle and business rules of Items.
 */
@Service
public class ItemModel {

    public static final String STATUS_FOUND = "Found";
    public static final String STATUS_LOST = "Lost";
    public static final String STATUS_CLAIMED = "Claimed";

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;

    /**
     * @param itemRepository The repository for item data.
     * @param categoryRepository The repository for category verification.
     */
    public ItemModel(ItemRepository itemRepository, CategoryRepository categoryRepository) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Validates that an item's description meets requirements.
     *
     * @param description The description text to validate.
     * @throws ValidationException if the description is null or empty.
     */
    public void validateDescription(String description) {
        ItemValidator.validateDescription(description);
    }

    /**
     * Validates that a reporting date is realistic (not in the future).
     *
     * @param date The date to validate.
     * @throws ValidationException if the date is null or in the future.
     */
    public void validateReportDate(LocalDateTime date) {
        ItemValidator.validateReportDate(date);
    }

    /**
     * Determines if an item's current state allows it to be marked as "Claimed".
     *
     * @param currentStatus The current status of the item.
     * @return {@code true} if transition is allowed; {@code false} otherwise.
     */
    public boolean canTransitionToClaimed(String currentStatus) {
        return STATUS_FOUND.equalsIgnoreCase(currentStatus);
    }

    /**
     * Updates an item's status while enforcing workflow rules.
     *
     * Transitions to 'Claimed' are strictly blocked unless the item
     * is currently 'Found'.
     *
     * @param item The item entity to update.
     * @param newStatus The target status.
     * @throws InvalidWorkflowException if the transition violates business rules.
     */
    public void transitionStatus(Item item, String newStatus) {
        if (item == null || newStatus == null) return;

        if (STATUS_CLAIMED.equalsIgnoreCase(newStatus) && !canTransitionToClaimed(item.getStatus())) {
            throw new InvalidWorkflowException("Cannot mark item as Claimed unless its status is Found.");
        }

        item.setStatus(newStatus);
        itemRepository.updateStatus(item.getId(), newStatus);
    }

    /**
     * Registers a new lost or found item in the system.
     *
     * Business Rules:
     *  Description must not be empty.
     *  Report date must not be in the future.
     *  Referential Integrity: The item must be linked to an existing category.
     *
     * @param item The item entity to save.
     * @throws ValidationException if validation or category verification fails.
     */
    public void registerItem(Item item) {
        ItemValidator.validateTitle(item.getTitle());
        validateDescription(item.getDescription());
        validateReportDate(item.getDateReported());

        if (item.getCategoryId() == null || categoryRepository.findById(item.getCategoryId()) == null) {
            throw new ValidationException("Item must have a valid category.");
        }
        itemRepository.save(item);
    }

    public void registerItem(Item item, User actor) {
        if (STATUS_LOST.equalsIgnoreCase(item.getStatus())
                && (actor == null || !UserModel.ROLE_ADMIN.equalsIgnoreCase(actor.getRole()))) {
            throw new ValidationException("Only administrators can register lost items.");
        }
        if (STATUS_LOST.equalsIgnoreCase(item.getStatus()) && item.getHighValue() == null) {
            throw new ValidationException("High-value classification is required for lost items.");
        }
        registerItem(item);
    }

    public void updateHighValue(Integer itemId, boolean highValue, User actor) {
        if (actor == null || !UserModel.ROLE_ADMIN.equalsIgnoreCase(actor.getRole())) {
            throw new ValidationException("Only administrators can change high-value classification.");
        }
        itemRepository.updateHighValue(itemId, highValue);
    }
}

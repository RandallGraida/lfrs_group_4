package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Claimant;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.validator.ClaimValidator;

/**
 * Handles business logic and workflow for Claims.
 */
public class ClaimModel extends BaseModel {

    private final ItemModel itemModel = new ItemModel();

    /**
     * Validates if a claim can be processed.
     */
    public void validateClaim(Item item, Claimant claimant) {
        ClaimValidator.validateItemAvailability(item);
        ClaimValidator.validateClaimant(claimant);
    }

    /**
     * Processes a claim by updating the item status.
     */
    public void processClaim(Item item, Claimant claimant) {
        validateClaim(item, claimant);
        itemModel.transitionStatus(item, ItemModel.STATUS_CLAIMED);
    }
}

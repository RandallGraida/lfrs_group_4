package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Claim;
import org.example.lfrs_group_4_oop.entity.Claimant;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.repository.ClaimRepository;
import org.example.lfrs_group_4_oop.repository.ClaimantRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.validator.ClaimValidator;

/**
 * Handles business logic and workflow for Claims.
 */
public class ClaimModel extends BaseModel {

    private final ClaimRepository claimRepository;
    private final ClaimantRepository claimantRepository;
    private final ItemRepository itemRepository;

    public ClaimModel(ClaimRepository claimRepository, 
                      ClaimantRepository claimantRepository, 
                      ItemRepository itemRepository) {
        this.claimRepository = claimRepository;
        this.claimantRepository = claimantRepository;
        this.itemRepository = itemRepository;
    }

    /**
     * Validates if a claim can be processed.
     */
    public void validateClaim(Item item, Claimant claimant) {
        ClaimValidator.validateItemAvailability(item);
        ClaimValidator.validateClaimant(claimant);
    }

    /**
     * Processes a claim by:
     * 1. Saving the Claimant.
     * 2. Updating the Item status to 'Claimed'.
     * 3. Saving the Claim record linking them.
     * This acts as an atomic business operation.
     */
    public void processClaim(Item item, Claimant claimant, Claim claim) {
        validateClaim(item, claimant);

        // 1. Create/Save Claimant
        claimantRepository.save(claimant);
        // Assuming save() updates the claimant object with the generated ID

        // 2. Update Item status to "Claimed"
        item.setStatus(ItemModel.STATUS_CLAIMED);
        itemRepository.updateStatus(item.getId(), ItemModel.STATUS_CLAIMED);

        // 3. Create/Save Claim record
        claim.setItemId(item.getId());
        claim.setClaimantId(claimant.getId());
        claimRepository.save(claim);
    }
}

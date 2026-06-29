package org.example.lfrs_group_4_oop.feature.claims.api.model;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;
import org.example.lfrs_group_4_oop.feature.claims.api.persistence.ClaimRepository;
import org.example.lfrs_group_4_oop.feature.claims.api.persistence.ClaimantRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.claims.api.validation.ClaimValidator;
import org.springframework.stereotype.Service;

/**
 * This model handles the coordination between claimants, items, and claim records.
 * It ensures that claims are processed as business operations, maintaining
 * consistency across multiple database entities.
 */
@Service
public class ClaimModel {

    private final ClaimRepository claimRepository;
    private final ClaimantRepository claimantRepository;
    private final ItemRepository itemRepository;

    /**
     * Constructs a new ClaimModel with its required repository dependencies.
     *
     * @param claimRepository The repository for claim records.
     * @param claimantRepository The repository for claimant information.
     * @param itemRepository The repository for item status updates.
     */
    public ClaimModel(ClaimRepository claimRepository,
                      ClaimantRepository claimantRepository,
                      ItemRepository itemRepository) {
        this.claimRepository = claimRepository;
        this.claimantRepository = claimantRepository;
        this.itemRepository = itemRepository;
    }

    /**
     * Performs a pre-check to determine if a claim can be legally processed.
     *
     * @param item The item being claimed.
     * @param claimant The person making the claim.
     * @throws ValidationException if claimant data is incomplete.
     * @throws InvalidWorkflowException if the item status is not 'Found'.
     */
    public void validateClaim(Item item, Claimant claimant) {
        ClaimValidator.validateItemAvailability(item);
        ClaimValidator.validateClaimant(claimant);
    }

    /**
     * Orchestrates the multi-step process of claiming a found item.
     *
     * Business Workflow:
     *   Validation: Verify that the item is available and claimant data is valid.
     *   Claimant Registration: Persist the claimant's information to the database.
     *   Item Update: Transition the item's status from 'Found' to 'Claimed'.
     *   Claim Logging: Create a formal claim record linking the item and claimant.
     *
     * @param item The item being claimed.
     * @param claimant The entity representing the claimant.
     * @param claim The claim record entity to be populated and saved.
     * @throws ValidationException if any part of the data validation fails.
     * @throws InvalidWorkflowException if the item is not in a claimable state.
     */
    public void processClaim(Item item, Claimant claimant, Claim claim) {
        validateClaim(item, claimant);

        claimantRepository.save(claimant);

        item.setStatus(ItemModel.STATUS_CLAIMED);
        itemRepository.updateStatus(item.getId(), ItemModel.STATUS_CLAIMED);

        claim.setItemId(item.getId());
        claim.setClaimantId(claimant.getId());
        if (claim.getClaimDate() == null) {
            claim.setClaimDate(java.time.LocalDateTime.now());
        }
        claimRepository.save(claim);
    }
}

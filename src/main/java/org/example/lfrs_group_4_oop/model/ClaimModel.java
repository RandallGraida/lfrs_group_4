package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Claim;
import org.example.lfrs_group_4_oop.entity.Claimant;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.repository.ClaimRepository;
import org.example.lfrs_group_4_oop.repository.ClaimantRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.validator.ClaimValidator;

/**
 * Service-layer model for managing the complex business workflow of item Claims.
 * 
 * <p>This model handles the coordination between claimants, items, and claim records.
 * It ensures that claims are processed as atomic-like business operations, maintaining
 * consistency across multiple database entities.</p>
 */
public class ClaimModel extends BaseModel {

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
     * <p>Business Workflow:
     * <ol>
     *   <li><b>Validation:</b> Verify that the item is available and claimant data is valid.</li>
     *   <li><b>Claimant Registration:</b> Persist the claimant's information to the database.</li>
     *   <li><b>Item Update:</b> Transition the item's status from 'Found' to 'Claimed'.</li>
     *   <li><b>Claim Logging:</b> Create a formal claim record linking the item and claimant.</li>
     * </ol>
     * </p>
     * 
     * @param item The item being claimed.
     * @param claimant The entity representing the claimant.
     * @param claim The claim record entity to be populated and saved.
     * @throws ValidationException if any part of the data validation fails.
     * @throws InvalidWorkflowException if the item is not in a claimable state.
     */
    public void processClaim(Item item, Claimant claimant, Claim claim) {
        // Step 1: Pre-process validation
        validateClaim(item, claimant);

        // Step 2: Persist the Claimant
        // The repository save() implementation is expected to populate the claimant.id
        claimantRepository.save(claimant);

        // Step 3: Transition Item status to "Claimed"
        item.setStatus(ItemModel.STATUS_CLAIMED);
        itemRepository.updateStatus(item.getId(), ItemModel.STATUS_CLAIMED);

        // Step 4: Link and persist the final Claim record
        claim.setItemId(item.getId());
        claim.setClaimantId(claimant.getId());
        claimRepository.save(claim);
    }
}

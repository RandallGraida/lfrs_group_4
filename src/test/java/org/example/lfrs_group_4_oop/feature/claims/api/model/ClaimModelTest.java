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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ClaimModel} focusing on complex business workflows.
 * 
 * <p>These tests verify that multi-step operations like "processClaim" 
 * correctly coordinate across multiple repositories and maintain logical 
 * consistency.</p>
 */
public class ClaimModelTest {

    private ClaimRepository claimRepository;
    private ClaimantRepository claimantRepository;
    private ItemRepository itemRepository;
    private ClaimModel claimModel;

    private Item foundItem;
    private Item lostItem;
    private Claimant validClaimant;

    @BeforeEach
    public void setUp() {
        claimRepository = mock(ClaimRepository.class);
        claimantRepository = mock(ClaimantRepository.class);
        itemRepository = mock(ItemRepository.class);
        claimModel = new ClaimModel(claimRepository, claimantRepository, itemRepository);

        foundItem = new Item();
        foundItem.setId(1);
        foundItem.setStatus(ItemModel.STATUS_FOUND);
        
        lostItem = new Item();
        lostItem.setId(2);
        lostItem.setStatus(ItemModel.STATUS_LOST);
        
        validClaimant = new Claimant(1, "John Doe", "ID123");
    }

    /**
     * Verifies that the model correctly blocks claims for unavailable items.
     */
    @Test
    public void testValidateClaim() {
        assertDoesNotThrow(() -> claimModel.validateClaim(foundItem, validClaimant));
        
        // Assert: Cannot claim a "Lost" item
        assertThrows(InvalidWorkflowException.class, () -> claimModel.validateClaim(lostItem, validClaimant));
        
        // Assert: Cannot claim with invalid claimant data
        Claimant invalidClaimant = new Claimant(); // Missing name
        assertThrows(ValidationException.class, () -> claimModel.validateClaim(foundItem, invalidClaimant));
        
        assertThrows(ValidationException.class, () -> claimModel.validateClaim(null, validClaimant));
        assertThrows(ValidationException.class, () -> claimModel.validateClaim(foundItem, null));
    }

    /**
     * Verifies the successful coordination of the multi-step processClaim workflow.
     */
    @Test
    public void testProcessClaim() {
        Claim claim = new Claim();
        assertDoesNotThrow(() -> claimModel.processClaim(foundItem, validClaimant, claim));
        
        // Verify Item state change
        assertEquals(ItemModel.STATUS_CLAIMED, foundItem.getStatus());
        
        // Verify Repository coordination
        verify(claimantRepository).save(validClaimant);
        verify(itemRepository).updateStatus(1, ItemModel.STATUS_CLAIMED);
        verify(claimRepository).save(claim);
        
        // Verify correct linking IDs
        assertEquals(1, claim.getItemId());
        assertEquals(1, claim.getClaimantId());
    }

    @Test
    public void testProcessClaim_ClaimantSaveFails_DoesNotSaveClaimOrUpdateItem() {
        Claim claim = new Claim();
        doThrow(new RuntimeException("DB Error")).when(claimantRepository).save(any());

        assertThrows(RuntimeException.class, () -> claimModel.processClaim(foundItem, validClaimant, claim));

        verify(claimRepository, never()).save(any());
        verify(itemRepository, never()).updateStatus(anyInt(), anyString());
    }

    /**
     * Verifies that the entire processClaim workflow is blocked if pre-conditions fail.
     */
    @Test
    public void testProcessClaimInvalidItem() {
        Claim claim = new Claim();
        
        // Attempt to claim a "Lost" item
        assertThrows(InvalidWorkflowException.class, () -> claimModel.processClaim(lostItem, validClaimant, claim));
        
        // Verify that no database updates were attempted
        assertEquals(ItemModel.STATUS_LOST, lostItem.getStatus());
        verify(claimantRepository, never()).save(any());
        verify(itemRepository, never()).updateStatus(anyInt(), anyString());
        verify(claimRepository, never()).save(any());
    }
}

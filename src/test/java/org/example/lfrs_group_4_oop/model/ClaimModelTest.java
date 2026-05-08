package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Claim;
import org.example.lfrs_group_4_oop.entity.Claimant;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.repository.ClaimRepository;
import org.example.lfrs_group_4_oop.repository.ClaimantRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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

    @Test
    public void testValidateClaim() {
        assertDoesNotThrow(() -> claimModel.validateClaim(foundItem, validClaimant));
        
        assertThrows(InvalidWorkflowException.class, () -> claimModel.validateClaim(lostItem, validClaimant));
        
        Claimant invalidClaimant = new Claimant(); // Missing name
        assertThrows(ValidationException.class, () -> claimModel.validateClaim(foundItem, invalidClaimant));
        
        assertThrows(ValidationException.class, () -> claimModel.validateClaim(null, validClaimant));
        assertThrows(ValidationException.class, () -> claimModel.validateClaim(foundItem, null));
    }

    @Test
    public void testProcessClaim() {
        Claim claim = new Claim();
        assertDoesNotThrow(() -> claimModel.processClaim(foundItem, validClaimant, claim));
        
        assertEquals(ItemModel.STATUS_CLAIMED, foundItem.getStatus());
        verify(claimantRepository).save(validClaimant);
        verify(itemRepository).updateStatus(1, ItemModel.STATUS_CLAIMED);
        verify(claimRepository).save(claim);
        
        assertEquals(1, claim.getItemId());
        assertEquals(1, claim.getClaimantId());
    }

    @Test
    public void testProcessClaimInvalidItem() {
        Claim claim = new Claim();
        assertThrows(InvalidWorkflowException.class, () -> claimModel.processClaim(lostItem, validClaimant, claim));
        
        assertEquals(ItemModel.STATUS_LOST, lostItem.getStatus());
        verify(claimantRepository, never()).save(any());
        verify(itemRepository, never()).updateStatus(anyInt(), anyString());
        verify(claimRepository, never()).save(any());
    }
}

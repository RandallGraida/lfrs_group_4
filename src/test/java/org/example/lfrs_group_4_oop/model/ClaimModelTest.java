package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.Claimant;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ClaimModelTest {

    private final ClaimModel claimModel = new ClaimModel();
    private Item foundItem;
    private Item lostItem;
    private Claimant validClaimant;

    @BeforeEach
    public void setUp() {
        foundItem = new Item();
        foundItem.setStatus(ItemModel.STATUS_FOUND);
        
        lostItem = new Item();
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
        assertDoesNotThrow(() -> claimModel.processClaim(foundItem, validClaimant));
        assertEquals(ItemModel.STATUS_CLAIMED, foundItem.getStatus());
        
        assertThrows(InvalidWorkflowException.class, () -> claimModel.processClaim(lostItem, validClaimant));
        assertEquals(ItemModel.STATUS_LOST, lostItem.getStatus());
    }
}

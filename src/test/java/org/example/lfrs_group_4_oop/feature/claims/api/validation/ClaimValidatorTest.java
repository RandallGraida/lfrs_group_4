package org.example.lfrs_group_4_oop.feature.claims.api.validation;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.InvalidWorkflowException;
import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ClaimValidatorTest {

    @Test
    public void testValidateClaimant() {
        Claimant claimant = new Claimant();
        claimant.setName("John Doe");
        assertDoesNotThrow(() -> ClaimValidator.validateClaimant(claimant));

        claimant.setName("");
        assertThrows(ValidationException.class, () -> ClaimValidator.validateClaimant(claimant));

        assertThrows(ValidationException.class, () -> ClaimValidator.validateClaimant(null));
    }

    @Test
    public void testValidateItemAvailability() {
        Item item = new Item();
        item.setStatus("Found");
        assertDoesNotThrow(() -> ClaimValidator.validateItemAvailability(item));

        item.setStatus("Lost");
        assertThrows(InvalidWorkflowException.class, () -> ClaimValidator.validateItemAvailability(item));

        assertThrows(ValidationException.class, () -> ClaimValidator.validateItemAvailability(null));
    }
}

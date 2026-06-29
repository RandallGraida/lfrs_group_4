package org.example.lfrs_group_4_oop.feature.claims.api.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ClaimantTest {

    @Test
    public void testParameterizedConstructorAndGetters() {
        Claimant claimant = new Claimant(1, "Alice Smith", "ID12345");
        assertEquals(1, claimant.getId());
        assertEquals("Alice Smith", claimant.getName());
        assertEquals("ID12345", claimant.getIdNumber());
    }

    @Test
    public void testDefaultConstructorAndSetters() {
        Claimant claimant = new Claimant();
        claimant.setId(2);
        claimant.setName("Bob Jones");
        claimant.setIdNumber("ID67890");
        
        assertEquals(2, claimant.getId());
        assertEquals("Bob Jones", claimant.getName());
        assertEquals("ID67890", claimant.getIdNumber());
    }
}

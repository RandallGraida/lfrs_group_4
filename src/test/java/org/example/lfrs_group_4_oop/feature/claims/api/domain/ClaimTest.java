package org.example.lfrs_group_4_oop.feature.claims.api.domain;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ClaimTest {

    @Test
    public void testParameterizedConstructorAndGetters() {
        LocalDateTime now = LocalDateTime.now();
        Claim claim = new Claim(1, 10, 20, now);
        
        assertEquals(1, claim.getId());
        assertEquals(10, claim.getItemId());
        assertEquals(20, claim.getClaimantId());
        assertEquals(now, claim.getClaimDate());
    }

    @Test
    public void testDefaultConstructorAndSetters() {
        Claim claim = new Claim();
        LocalDateTime now = LocalDateTime.now();
        
        claim.setId(100);
        claim.setItemId(50);
        claim.setClaimantId(60);
        claim.setClaimDate(now);

        assertEquals(100, claim.getId());
        assertEquals(50, claim.getItemId());
        assertEquals(60, claim.getClaimantId());
        assertEquals(now, claim.getClaimDate());
    }
}

package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseRepository;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import java.util.List;

/**
 * Contract for Claim-related data operations.
 */
public interface ClaimRepository extends BaseRepository<Claim> {
    List<Claim> findByItemId(Integer itemId);
}

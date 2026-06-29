package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseRepository;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;

/**
 * Contract for Claimant-related data operations.
 */
public interface ClaimantRepository extends BaseRepository<Claimant> {
    Claimant findByIdNumber(String idNumber);
}

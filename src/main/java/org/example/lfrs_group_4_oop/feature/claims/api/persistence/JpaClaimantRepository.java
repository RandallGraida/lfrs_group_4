package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for the Claimant entity.
 */
@Repository
public interface JpaClaimantRepository extends JpaRepository<Claimant, Integer> {
    Optional<Claimant> findByIdNumber(String idNumber);
}

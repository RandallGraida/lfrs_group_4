package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository for the Claim entity.
 */
@Repository
public interface JpaClaimRepository extends JpaRepository<Claim, Integer> {
    List<Claim> findByItemId(Integer itemId);
}

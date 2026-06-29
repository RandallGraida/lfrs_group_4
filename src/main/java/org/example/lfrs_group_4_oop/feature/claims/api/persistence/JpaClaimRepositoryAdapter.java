package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adapter that maps ClaimRepository calls to JpaClaimRepository.
 * Annotated with @Primary to resolve ambiguity in the Spring context.
 */
@Component
@Primary
public class JpaClaimRepositoryAdapter implements ClaimRepository {

    private final JpaClaimRepository jpaRepository;

    public JpaClaimRepositoryAdapter(JpaClaimRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Claim claim) {
        Claim saved = jpaRepository.save(claim);
        claim.setId(saved.getId());
    }

    @Override
    public void update(Claim claim) {
        jpaRepository.save(claim);
    }

    @Override
    public void delete(Integer id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Claim findById(Integer id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public List<Claim> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public List<Claim> findByItemId(Integer itemId) {
        return jpaRepository.findByItemId(itemId);
    }
}

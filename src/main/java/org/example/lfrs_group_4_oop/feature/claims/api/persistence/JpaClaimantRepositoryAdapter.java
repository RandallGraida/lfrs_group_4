package org.example.lfrs_group_4_oop.feature.claims.api.persistence;

import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adapter that maps ClaimantRepository calls to JpaClaimantRepository.
 * Annotated with @Primary to resolve ambiguity in the Spring context.
 */
@Component
@Primary
public class JpaClaimantRepositoryAdapter implements ClaimantRepository {

    private final JpaClaimantRepository jpaRepository;

    public JpaClaimantRepositoryAdapter(JpaClaimantRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Claimant claimant) {
        Claimant saved = jpaRepository.save(claimant);
        claimant.setId(saved.getId());
    }

    @Override
    public void update(Claimant claimant) {
        jpaRepository.save(claimant);
    }

    @Override
    public void delete(Integer id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Claimant findById(Integer id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public List<Claimant> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Claimant findByIdNumber(String idNumber) {
        return jpaRepository.findByIdNumber(idNumber).orElse(null);
    }
}

package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the ArchivedItem entity.
 */
@Repository
public interface JpaArchivedItemRepository extends JpaRepository<ArchivedItem, Integer> {
}

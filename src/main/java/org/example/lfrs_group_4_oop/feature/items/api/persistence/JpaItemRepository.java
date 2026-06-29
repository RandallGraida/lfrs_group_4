package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for the Item entity.
 */
@Repository
public interface JpaItemRepository extends JpaRepository<Item, Integer> {

    List<Item> findByStatus(String status);

    @Modifying
    @Query("UPDATE Item i SET i.status = :status WHERE i.id = :id")
    void updateStatus(Integer id, String status);

    @Modifying
    @Query("UPDATE Item i SET i.highValue = :highValue WHERE i.id = :id")
    void updateHighValue(Integer id, boolean highValue);

    @Query(value = "SELECT * FROM items WHERE status = 'Lost' AND date_reported < :cutoff ORDER BY date_reported ASC LIMIT :limit", nativeQuery = true)
    List<Item> findRetentionCandidates(LocalDateTime cutoff, int limit);
}

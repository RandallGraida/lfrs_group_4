package org.example.lfrs_group_4_oop.repository;

import org.example.lfrs_group_4_oop.entity.Item;
import java.util.List;

/**
 * Contract for Item-related data operations.
 */
public interface ItemRepository extends BaseRepository<Item> {
    List<Item> searchByDescription(String description);
    List<Item> findByStatus(String status);
    void updateStatus(Integer id, String status);
}

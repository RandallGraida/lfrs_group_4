package org.example.lfrs_group_4_oop.repository;

import org.example.lfrs_group_4_oop.entity.Item;
import java.util.List;

/**
 * Contract for Item-related data operations.
 */
public interface ItemRepository extends BaseRepository<Item> {
    /**
     * Searches for items by description keywords.
     * 
     * @param keyword The search keyword.
     * @return List of matching items.
     */
    List<Item> searchByDescription(String keyword);
    
    List<Item> findByStatus(String status);
    void updateStatus(Integer id, String status);
}

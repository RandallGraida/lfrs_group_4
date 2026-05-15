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
    
    /**
     * Searches for items using combined optional filters.
     */
    List<Item> searchWithFilters(String keyword, String status, Integer categoryId, Integer year, Integer month, Integer reporterId);
    
    void updateStatus(Integer id, String status);
}

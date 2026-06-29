package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.shared.persistence.support.BaseRepository;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;

/**
 * Contract for Category-related data operations.
 */
public interface CategoryRepository extends BaseRepository<Category> {
    Category findByCategoryName(String categoryName);
}

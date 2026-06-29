package org.example.lfrs_group_4_oop.feature.items.api.support;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;

import java.util.ArrayList;
import java.util.List;

public final class CategoryCacheService {

    private static List<Category> cachedCategories;

    private CategoryCacheService() {
    }

    public static synchronized List<Category> getCategories(CategoryRepository repository) {
        if (cachedCategories == null) {
            cachedCategories = new ArrayList<>(repository.findAll());
        }
        return new ArrayList<>(cachedCategories);
    }

    public static synchronized void invalidate() {
        cachedCategories = null;
    }
}

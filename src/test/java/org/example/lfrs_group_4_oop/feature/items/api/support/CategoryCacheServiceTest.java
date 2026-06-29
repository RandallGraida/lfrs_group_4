package org.example.lfrs_group_4_oop.feature.items.api.support;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryCacheServiceTest {

    @BeforeEach
    void setUp() {
        CategoryCacheService.invalidate();
    }

    @Test
    void categoriesCache_WorksCorrectly() {
        CategoryRepository repository = mock(CategoryRepository.class);
        Category category = new Category();
        category.setId(1);
        category.setCategoryName("Electronics");

        when(repository.findAll()).thenReturn(List.of(category));

        var first = CategoryCacheService.getCategories(repository);
        var second = CategoryCacheService.getCategories(repository);

        assertEquals(first, second);
        verify(repository, times(1)).findAll();

        CategoryCacheService.invalidate();
        CategoryCacheService.getCategories(repository);
        verify(repository, times(2)).findAll();
    }
}

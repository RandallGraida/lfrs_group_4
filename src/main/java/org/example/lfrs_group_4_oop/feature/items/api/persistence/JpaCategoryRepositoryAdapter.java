package org.example.lfrs_group_4_oop.feature.items.api.persistence;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Adapter that maps CategoryRepository calls to JpaCategoryRepository.
 * Annotated with @Primary to resolve ambiguity in the Spring context.
 */
@Component
@Primary
public class JpaCategoryRepositoryAdapter implements CategoryRepository {

    private final JpaCategoryRepository jpaRepository;

    public JpaCategoryRepositoryAdapter(JpaCategoryRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(Category category) {
        Category saved = jpaRepository.save(category);
        category.setId(saved.getId());
    }

    @Override
    public void update(Category category) {
        jpaRepository.save(category);
    }

    @Override
    public void delete(Integer id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public Category findById(Integer id) {
        return jpaRepository.findById(id).orElse(null);
    }

    @Override
    public List<Category> findAll() {
        return jpaRepository.findAll();
    }

    @Override
    public Category findByCategoryName(String categoryName) {
        return jpaRepository.findByCategoryName(categoryName).orElse(null);
    }
}

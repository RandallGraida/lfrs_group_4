package org.example.lfrs_group_4_oop.feature.items.api.domain;

import org.example.lfrs_group_4_oop.shared.primitives.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/**
 * Represents an item category.
 */
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {
    @Column(name = "category_name", unique = true)
    private String categoryName;

    public Category() {
    }

    public Category(Integer id, String categoryName) {
        this.id = id;
        this.categoryName = categoryName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + id +
                ", categoryName='" + categoryName + '\'' +
                '}';
    }
}

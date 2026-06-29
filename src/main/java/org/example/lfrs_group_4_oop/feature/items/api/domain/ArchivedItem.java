package org.example.lfrs_group_4_oop.feature.items.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Immutable historical snapshot of a high-value lost item.
 */
@Entity
@Table(name = "archived_items")
public class ArchivedItem extends AbstractItem {

    @Column(name = "original_item_id", unique = true)
    private Integer originalItemId;

    @Column(name = "category_name")
    private String categoryName;

    @Column(name = "archived_at")
    private LocalDateTime archivedAt;

    @Column(name = "reporter_name")
    private String reporterName;

    public ArchivedItem() {
    }

    public Integer getOriginalItemId() {
        return originalItemId;
    }

    public void setOriginalItemId(Integer originalItemId) {
        this.originalItemId = originalItemId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public LocalDateTime getArchivedAt() {
        return archivedAt;
    }

    public void setArchivedAt(LocalDateTime archivedAt) {
        this.archivedAt = archivedAt;
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }
}

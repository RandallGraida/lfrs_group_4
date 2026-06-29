package org.example.lfrs_group_4_oop.feature.items.api.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Represents a lost or found item.
 */
@Entity
@Table(name = "items")
public class Item extends AbstractItem {

    @Column(name = "category_id")
    private Integer categoryId;

    @Column(name = "reporter_id")
    private Integer reporterId;

    @Transient
    private String reporterName;

    /**
     * Default constructor for reflection and persistence frameworks.
     */
    public Item() {
    }

    public String getReporterName() {
        return reporterName;
    }

    public void setReporterName(String reporterName) {
        this.reporterName = reporterName;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getReporterId() {
        return reporterId;
    }

    public void setReporterId(Integer reporterId) {
        this.reporterId = reporterId;
    }

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", imagePath='" + imagePath + '\'' +
                ", dateReported=" + dateReported +
                ", status='" + status + '\'' +
                ", location='" + location + '\'' +
                ", categoryId=" + categoryId +
                ", reporterId=" + reporterId +
                '}';
    }
}

package org.example.lfrs_group_4_oop.feature.items.api.domain;

import org.example.lfrs_group_4_oop.shared.primitives.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import java.time.LocalDateTime;

/**
 * Base class containing shared fields and properties for both active items and archived items.
 */
@MappedSuperclass
public abstract class AbstractItem extends BaseEntity {

    protected String title;
    protected String description;

    @Column(name = "image_path")
    protected String imagePath;

    @Column(name = "date_reported")
    protected LocalDateTime dateReported;

    protected String status;
    protected String location;

    @Column(name = "is_high_value")
    protected Boolean highValue;

    @Transient
    protected MapZone mapZone;

    public AbstractItem() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    public LocalDateTime getDateReported() {
        return dateReported;
    }

    public void setDateReported(LocalDateTime dateReported) {
        this.dateReported = dateReported;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Boolean getHighValue() {
        return highValue;
    }

    public boolean isHighValue() {
        return Boolean.TRUE.equals(highValue);
    }

    public void setHighValue(Boolean highValue) {
        this.highValue = highValue;
    }

    public MapZone getMapZone() {
        return mapZone;
    }

    public void setMapZone(MapZone mapZone) {
        this.mapZone = mapZone;
    }
}

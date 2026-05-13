package org.example.lfrs_group_4_oop.dto;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Data Transfer Object (DTO) for displaying Item information in the UI.
 * 
 * This class aggregates raw item data with category names and provides
 * pre-formatted strings for human-readable display, especially for dates.
 */
public class ItemDisplayDto {
    private final Integer id;
    private final String title;
    private final String description;
    private final String imagePath;
    private final String categoryName;
    private final String status;
    private final String location;
    private final String displayDate;

    private static final DateTimeFormatter DISPLAY_FORMATTER = 
            DateTimeFormatter.ofPattern("MMM dd, yyyy", Locale.ENGLISH);

    /**
     * Constructs a new ItemDisplayDto.
     * 
     * @param id The item's unique identifier.
     * @param title The item's title.
     * @param description The item's description.
     * @param imagePath The file path to the item's uploaded image.
     * @param categoryName The human-readable name of the category.
     * @param status The current status (LOST, FOUND, CLAIMED).
     * @param location The location where the item was lost or found.
     * @param rawDate The raw LocalDateTime to be formatted.
     */
    public ItemDisplayDto(Integer id, String title, String description, String imagePath, String categoryName, 
                          String status, String location, LocalDateTime rawDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.imagePath = imagePath;
        this.categoryName = categoryName;
        this.status = status;
        this.location = location;
        this.displayDate = (rawDate != null) ? rawDate.format(DISPLAY_FORMATTER) : "N/A";
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public String getStatus() {
        return status;
    }

    public String getLocation() {
        return location;
    }

    public String getDisplayDate() {
        return displayDate;
    }

    @Override
    public String toString() {
        return "ItemDisplayDto{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", categoryName='" + categoryName + '\'' +
                ", status='" + status + '\'' +
                ", location='" + location + '\'' +
                ", displayDate='" + displayDate + '\'' +
                '}';
    }
}

package org.example.lfrs_group_4_oop.service;

import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;

import java.util.List;

/**
 * Service for calculating report metrics and overview data.
 */
public record ReportService(ItemRepository itemRepository) {

    /**
     * Calculates metrics directly from a provided list of items in-memory.
     * This avoids hitting the database for filtered views.
     */
    public DashboardMetrics calculateMetrics(List<Item> currentItems) {
        if (currentItems == null || currentItems.isEmpty()) {
            return new DashboardMetrics(0, 0, 0, 0, 0);
        }

        long total = currentItems.size();
        long lost = currentItems.stream()
                .filter(item -> ItemModel.STATUS_LOST.equalsIgnoreCase(item.getStatus()))
                .count();
        long found = currentItems.stream()
                .filter(item -> ItemModel.STATUS_FOUND.equalsIgnoreCase(item.getStatus()))
                .count();
        long claimed = currentItems.stream()
                .filter(item -> ItemModel.STATUS_CLAIMED.equalsIgnoreCase(item.getStatus()))
                .count();
        // Maintain existing logic where unclaimed is equivalent to found for this specific system
        long unclaimed = found;

        return new DashboardMetrics(total, lost, found, claimed, unclaimed);
    }

    private List<Item> getItems(Integer reporterId) {
        if (reporterId == null) {
            return itemRepository.findAll();
        } else {
            return itemRepository.searchWithFilters(null, null, null, null, null, reporterId);
        }
    }

    public long getTotalReports() {
        return getTotalReports(null);
    }

    public long getTotalReports(Integer reporterId) {
        return getItems(reporterId).size();
    }

    public long getLostItemsCount() {
        return getLostItemsCount(null);
    }

    public long getLostItemsCount(Integer reporterId) {
        return countByStatus(ItemModel.STATUS_LOST, reporterId);
    }

    public long getFoundItemsCount() {
        return getFoundItemsCount(null);
    }

    public long getFoundItemsCount(Integer reporterId) {
        return countByStatus(ItemModel.STATUS_FOUND, reporterId);
    }

    public long getClaimedItemsCount() {
        return getClaimedItemsCount(null);
    }

    public long getClaimedItemsCount(Integer reporterId) {
        return countByStatus(ItemModel.STATUS_CLAIMED, reporterId);
    }

    public long getUnclaimedItemsCount() {
        return getUnclaimedItemsCount(null);
    }

    public long getUnclaimedItemsCount(Integer reporterId) {
        return getFoundItemsCount(reporterId);
    }

    private long countByStatus(String status, Integer reporterId) {
        return getItems(reporterId).stream()
                .filter(item -> status.equalsIgnoreCase(item.getStatus()))
                .count();
    }
}

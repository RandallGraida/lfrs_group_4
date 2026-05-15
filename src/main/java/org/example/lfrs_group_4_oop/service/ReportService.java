package org.example.lfrs_group_4_oop.service;

import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;

import java.util.List;

/**
 * Service for calculating report metrics and overview data.
 */
public class ReportService {

    private final ItemRepository itemRepository;

    public ReportService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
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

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

    /**
     * @return Total number of items reported in the system.
     */
    public long getTotalReports() {
        return itemRepository.findAll().size();
    }

    /**
     * @return Count of items currently marked as 'Lost'.
     */
    public long getLostItemsCount() {
        return countByStatus(ItemModel.STATUS_LOST);
    }

    /**
     * @return Count of items currently marked as 'Found'.
     */
    public long getFoundItemsCount() {
        return countByStatus(ItemModel.STATUS_FOUND);
    }

    /**
     * @return Count of items that have been 'Claimed'.
     */
    public long getClaimedItemsCount() {
        return countByStatus(ItemModel.STATUS_CLAIMED);
    }

    /**
     * @return Count of found items that remain unclaimed.
     * In this system, 'Found' items are those that have not yet been 'Claimed'.
     */
    public long getUnclaimedItemsCount() {
        return getFoundItemsCount();
    }

    private long countByStatus(String status) {
        return itemRepository.findAll().stream()
                .filter(item -> status.equalsIgnoreCase(item.getStatus()))
                .count();
    }
}

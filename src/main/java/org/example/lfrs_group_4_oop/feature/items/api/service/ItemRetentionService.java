package org.example.lfrs_group_4_oop.feature.items.api.service;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class ItemRetentionService {
    private static final Logger LOGGER = Logger.getLogger(ItemRetentionService.class.getName());
    private final ItemRepository itemRepository;
    private final ArchivedItemRepository archivedItemRepository;
    private final Clock clock;
    private final boolean enabled;
    private final int batchSize;

    @org.springframework.beans.factory.annotation.Autowired
    public ItemRetentionService(ItemRepository itemRepository,
                                ArchivedItemRepository archivedItemRepository,
                                @Value("${lfrs.retention.enabled:false}") boolean enabled,
                                @Value("${lfrs.retention.batch-size:100}") int batchSize) {
        this.itemRepository = itemRepository;
        this.archivedItemRepository = archivedItemRepository;
        this.clock = Clock.systemDefaultZone();
        this.enabled = enabled;
        this.batchSize = batchSize;
    }

    protected ItemRetentionService(ItemRepository itemRepository, ArchivedItemRepository archivedItemRepository,
                                    Clock clock, boolean enabled, int batchSize) {
        this.itemRepository = itemRepository;
        this.archivedItemRepository = archivedItemRepository;
        this.clock = clock;
        this.enabled = enabled;
        this.batchSize = batchSize;
    }

    @Scheduled(cron = "${lfrs.retention.cron:0 15 2 * * *}")
    @CacheEvict(cacheNames = {"items", "itemCounts", "itemMetrics", "itemTrends"}, allEntries = true)
    public RetentionResult runScheduledCleanup() {
        if (!enabled) {
            return new RetentionResult(0, 0, 0);
        }
        return processEligibleItems();
    }

    public RetentionResult processEligibleItems() {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Item> candidates = itemRepository.findRetentionCandidates(now.minusYears(5), batchSize);
        int archived = 0;
        int deleted = 0;
        int failed = 0;
        for (Item item : candidates) {
            try {
                if (item.isHighValue()) {
                    archivedItemRepository.archiveAndRemove(item, now);
                    archived++;
                } else {
                    archivedItemRepository.permanentlyDelete(item);
                    deleteManagedImage(item.getImagePath());
                    deleted++;
                }
            } catch (RuntimeException e) {
                failed++;
                LOGGER.log(Level.SEVERE, "Retention failed for item " + item.getId(), e);
            }
        }
        LOGGER.log(Level.INFO, "Retention completed: archived={0}, deleted={1}, failed={2}",
                new Object[]{archived, deleted, failed});
        return new RetentionResult(archived, deleted, failed);
    }

    private void deleteManagedImage(String imagePath) {
        if (imagePath == null || !imagePath.startsWith("uploads/")) {
            return;
        }
        try {
            Files.deleteIfExists(Path.of(imagePath).normalize());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Could not delete retained item image " + imagePath, e);
        }
    }

    public record RetentionResult(int archived, int deleted, int failed) {}
}

package org.example.lfrs_group_4_oop.util;

import javafx.scene.image.Image;
import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.dto.DashboardQueryState;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Frontend-only in-memory caches for repeated JavaFX dashboard and form reads.
 */
public final class ClientCacheService {

    private static final int MAX_DASHBOARD_PAGES = 16;
    private static final int MAX_DASHBOARD_METRICS = 16;
    private static final int MAX_DASHBOARD_TRENDS = 16;
    private static List<Category> cachedCategories;

    private static final Map<String, DashboardPageCacheEntry> DASHBOARD_PAGES =
            new LinkedHashMap<>(MAX_DASHBOARD_PAGES, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, DashboardPageCacheEntry> eldest) {
                    return size() > MAX_DASHBOARD_PAGES;
                }
            };

    private static final Map<String, DashboardMetrics> DASHBOARD_METRICS =
            new LinkedHashMap<>(MAX_DASHBOARD_METRICS, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, DashboardMetrics> eldest) {
                    return size() > MAX_DASHBOARD_METRICS;
                }
            };

    private static final Map<String, TrendMetrics> DASHBOARD_TRENDS =
            new LinkedHashMap<>(MAX_DASHBOARD_TRENDS, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, TrendMetrics> eldest) {
                    return size() > MAX_DASHBOARD_TRENDS;
                }
            };

    private static final Map<String, Image> IMAGE_CACHE =
            new LinkedHashMap<>(64, 0.75f, true) {
                @Override
                protected boolean removeEldestEntry(Map.Entry<String, Image> eldest) {
                    return size() > 64;
                }
            };

    private ClientCacheService() {
        // Utility class
    }

    public static synchronized List<Category> getCategories(CategoryRepository repository) {
        if (cachedCategories == null) {
            cachedCategories = new ArrayList<>(repository.findAll());
        }
        return new ArrayList<>(cachedCategories);
    }

    public static synchronized void invalidateCategories() {
        cachedCategories = null;
    }

    public static synchronized Optional<DashboardPageCacheEntry> getDashboardPage(DashboardQueryState queryState) {
        return Optional.ofNullable(DASHBOARD_PAGES.get(queryState.toCacheKey()));
    }

    public static synchronized void putDashboardPage(
            DashboardQueryState queryState,
            List<ItemDisplayDto> items) {
        DASHBOARD_PAGES.put(
                queryState.toCacheKey(),
                new DashboardPageCacheEntry(List.copyOf(items)));
    }

    public static synchronized Optional<DashboardMetrics> getDashboardMetrics(DashboardQueryState queryState) {
        return Optional.ofNullable(DASHBOARD_METRICS.get(queryState.toFilterCacheKey()));
    }

    public static synchronized void putDashboardMetrics(DashboardQueryState queryState, DashboardMetrics metrics) {
        DASHBOARD_METRICS.put(queryState.toFilterCacheKey(), metrics);
    }

    public static synchronized Optional<TrendMetrics> getDashboardTrends(DashboardQueryState queryState) {
        return Optional.ofNullable(DASHBOARD_TRENDS.get(queryState.toFilterCacheKey()));
    }

    public static synchronized void putDashboardTrends(DashboardQueryState queryState, TrendMetrics trends) {
        DASHBOARD_TRENDS.put(queryState.toFilterCacheKey(), trends);
    }

    public static synchronized void invalidateDashboardPages() {
        DASHBOARD_PAGES.clear();
        DASHBOARD_METRICS.clear();
        DASHBOARD_TRENDS.clear();
    }

    public static synchronized Optional<Image> getImage(String key) {
        return Optional.ofNullable(IMAGE_CACHE.get(key));
    }

    public static synchronized Image putImage(String key, Image image) {
        IMAGE_CACHE.put(key, image);
        return image;
    }

    public static synchronized void invalidateImages() {
        IMAGE_CACHE.clear();
    }

    public record DashboardPageCacheEntry(List<ItemDisplayDto> items) {
    }
}

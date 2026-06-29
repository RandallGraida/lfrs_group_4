package org.example.lfrs_group_4_oop.feature.reporting.api.support;

import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardQueryState;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.TrendMetrics;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DashboardCacheService {

    private static final int MAX_DASHBOARD_PAGES = 16;
    private static final int MAX_DASHBOARD_METRICS = 16;
    private static final int MAX_DASHBOARD_TRENDS = 16;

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

    private DashboardCacheService() {
    }

    public static synchronized Optional<DashboardPageCacheEntry> getPage(DashboardQueryState queryState) {
        return Optional.ofNullable(DASHBOARD_PAGES.get(queryState.toCacheKey()));
    }

    public static synchronized void putPage(DashboardQueryState queryState, List<ItemDisplayDto> items) {
        DASHBOARD_PAGES.put(queryState.toCacheKey(), new DashboardPageCacheEntry(List.copyOf(items)));
    }

    public static synchronized Optional<DashboardMetrics> getMetrics(DashboardQueryState queryState) {
        return Optional.ofNullable(DASHBOARD_METRICS.get(queryState.toFilterCacheKey()));
    }

    public static synchronized void putMetrics(DashboardQueryState queryState, DashboardMetrics metrics) {
        DASHBOARD_METRICS.put(queryState.toFilterCacheKey(), metrics);
    }

    public static synchronized Optional<TrendMetrics> getTrends(DashboardQueryState queryState) {
        return Optional.ofNullable(DASHBOARD_TRENDS.get(queryState.toFilterCacheKey()));
    }

    public static synchronized void putTrends(DashboardQueryState queryState, TrendMetrics trends) {
        DASHBOARD_TRENDS.put(queryState.toFilterCacheKey(), trends);
    }

    public static synchronized void invalidate() {
        DASHBOARD_PAGES.clear();
        DASHBOARD_METRICS.clear();
        DASHBOARD_TRENDS.clear();
    }

    public record DashboardPageCacheEntry(List<ItemDisplayDto> items) {
    }
}

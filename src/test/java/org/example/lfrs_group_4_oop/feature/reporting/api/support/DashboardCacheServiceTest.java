package org.example.lfrs_group_4_oop.feature.reporting.api.support;

import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardQueryState;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.StatusTrend;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.TrendMetrics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DashboardCacheServiceTest {

    @BeforeEach
    void setUp() {
        DashboardCacheService.invalidate();
    }

    @Test
    void dashboardPageCache_WorksCorrectly() {
        DashboardQueryState queryState = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 2, 10);
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(1)
                .title("Phone")
                .status("Lost")
                .build();
        DashboardMetrics metrics = new DashboardMetrics(12, 8, 3, 1, 3);
        TrendMetrics trends = new TrendMetrics(
                new StatusTrend(10, 5, 100.0),
                new StatusTrend(6, 4, 50.0),
                new StatusTrend(4, 1, 300.0),
                new StatusTrend(2, 1, 100.0),
                new StatusTrend(4, 1, 300.0));

        DashboardCacheService.putPage(queryState, List.of(dto));
        DashboardCacheService.putMetrics(queryState, metrics);
        DashboardCacheService.putTrends(queryState, trends);

        var cached = DashboardCacheService.getPage(queryState);
        var cachedMetrics = DashboardCacheService.getMetrics(queryState);
        var cachedTrends = DashboardCacheService.getTrends(queryState);
        assertTrue(cached.isPresent());
        assertTrue(cachedMetrics.isPresent());
        assertTrue(cachedTrends.isPresent());
        assertEquals(List.of(dto), cached.get().items());
        assertEquals(metrics, cachedMetrics.get());
        assertEquals(trends, cachedTrends.get());

        DashboardCacheService.invalidate();
        assertTrue(DashboardCacheService.getPage(queryState).isEmpty());
        assertTrue(DashboardCacheService.getMetrics(queryState).isEmpty());
        assertTrue(DashboardCacheService.getTrends(queryState).isEmpty());
    }

    @Test
    void dashboardMetricsCache_UsesFilterOnlyKey() {
        DashboardQueryState firstPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 1, 10);
        DashboardQueryState secondPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 2, 10);
        DashboardMetrics metrics = new DashboardMetrics(12, 12, 0, 0, 0);

        DashboardCacheService.putMetrics(firstPage, metrics);

        assertEquals(metrics, DashboardCacheService.getMetrics(secondPage).orElseThrow());
    }

    @Test
    void dashboardTrendsCache_UsesFilterOnlyKey() {
        DashboardQueryState firstPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 1, 10);
        DashboardQueryState secondPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 2, 10);
        TrendMetrics trends = new TrendMetrics(
                new StatusTrend(10, 5, 100.0),
                new StatusTrend(6, 4, 50.0),
                new StatusTrend(4, 1, 300.0),
                new StatusTrend(2, 1, 100.0),
                new StatusTrend(4, 1, 300.0));

        DashboardCacheService.putTrends(firstPage, trends);

        assertEquals(trends, DashboardCacheService.getTrends(secondPage).orElseThrow());
    }
}

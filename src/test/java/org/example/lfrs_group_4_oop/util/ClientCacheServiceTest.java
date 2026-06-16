package org.example.lfrs_group_4_oop.util;

import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.dto.DashboardQueryState;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.dto.StatusTrend;
import org.example.lfrs_group_4_oop.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientCacheServiceTest {

    @BeforeEach
    void setUp() {
        ClientCacheService.invalidateCategories();
        ClientCacheService.invalidateDashboardPages();
        ClientCacheService.invalidateImages();
    }

    @Test
    void categoriesCache_WorksCorrectly() {
        CategoryRepository repository = mock(CategoryRepository.class);
        Category category = new Category();
        category.setId(1);
        category.setCategoryName("Electronics");

        when(repository.findAll()).thenReturn(List.of(category));

        var first = ClientCacheService.getCategories(repository);
        var second = ClientCacheService.getCategories(repository);

        assertEquals(first, second);
        verify(repository, times(1)).findAll();

        ClientCacheService.invalidateCategories();
        ClientCacheService.getCategories(repository);
        verify(repository, times(2)).findAll();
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

        ClientCacheService.putDashboardPage(queryState, List.of(dto));
        ClientCacheService.putDashboardMetrics(queryState, metrics);
        ClientCacheService.putDashboardTrends(queryState, trends);

        var cached = ClientCacheService.getDashboardPage(queryState);
        var cachedMetrics = ClientCacheService.getDashboardMetrics(queryState);
        var cachedTrends = ClientCacheService.getDashboardTrends(queryState);
        assertTrue(cached.isPresent());
        assertTrue(cachedMetrics.isPresent());
        assertTrue(cachedTrends.isPresent());
        assertEquals(List.of(dto), cached.get().items());
        assertEquals(metrics, cachedMetrics.get());
        assertEquals(trends, cachedTrends.get());

        ClientCacheService.invalidateDashboardPages();
        assertTrue(ClientCacheService.getDashboardPage(queryState).isEmpty());
        assertTrue(ClientCacheService.getDashboardMetrics(queryState).isEmpty());
        assertTrue(ClientCacheService.getDashboardTrends(queryState).isEmpty());
    }

    @Test
    void dashboardMetricsCache_UsesFilterOnlyKey() {
        DashboardQueryState firstPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 1, 10);
        DashboardQueryState secondPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 2, 10);
        DashboardMetrics metrics = new DashboardMetrics(12, 12, 0, 0, 0);

        ClientCacheService.putDashboardMetrics(firstPage, metrics);

        assertEquals(metrics, ClientCacheService.getDashboardMetrics(secondPage).orElseThrow());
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

        ClientCacheService.putDashboardTrends(firstPage, trends);

        assertEquals(trends, ClientCacheService.getDashboardTrends(secondPage).orElseThrow());
    }
}

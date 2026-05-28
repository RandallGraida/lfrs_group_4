package org.example.lfrs_group_4_oop.util;

import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.dto.DashboardQueryState;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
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
    void getCategories_CachesUntilInvalidated() {
        CategoryRepository repository = mock(CategoryRepository.class);
        Category category = new Category(1, "Electronics");
        doReturn(List.of(category))
                .doReturn(List.of(new Category(2, "Books")))
                .when(repository)
                .findAll();

        List<Category> firstLoad = ClientCacheService.getCategories(repository);
        List<Category> cachedLoad = ClientCacheService.getCategories(repository);

        assertEquals(1, firstLoad.size());
        assertEquals(1, cachedLoad.size());
        verify(repository, times(1)).findAll();

        ClientCacheService.invalidateCategories();
        List<Category> refreshedLoad = ClientCacheService.getCategories(repository);

        assertEquals(2, refreshedLoad.getFirst().getId());
        verify(repository, times(2)).findAll();
    }

    @Test
    void dashboardPageCache_StoresAndInvalidatesPageResults() {
        DashboardQueryState queryState = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, 2, 10);
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(1)
                .title("Phone")
                .status("Lost")
                .build();
        DashboardMetrics metrics = new DashboardMetrics(12, 8, 3, 1, 3);

        ClientCacheService.putDashboardPage(queryState, List.of(dto));
        ClientCacheService.putDashboardMetrics(queryState, metrics);

        var cached = ClientCacheService.getDashboardPage(queryState);
        var cachedMetrics = ClientCacheService.getDashboardMetrics(queryState);
        assertTrue(cached.isPresent());
        assertTrue(cachedMetrics.isPresent());
        assertEquals(List.of(dto), cached.get().items());
        assertEquals(metrics, cachedMetrics.get());

        ClientCacheService.invalidateDashboardPages();
        assertTrue(ClientCacheService.getDashboardPage(queryState).isEmpty());
        assertTrue(ClientCacheService.getDashboardMetrics(queryState).isEmpty());
    }

    @Test
    void dashboardMetricsCache_UsesFilterOnlyKey() {
        DashboardQueryState firstPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, 1, 10);
        DashboardQueryState secondPage = new DashboardQueryState(
                "phone", "Lost", 1, 2026, 5, 7, 2, 10);
        DashboardMetrics metrics = new DashboardMetrics(12, 12, 0, 0, 0);

        ClientCacheService.putDashboardMetrics(firstPage, metrics);

        assertEquals(metrics, ClientCacheService.getDashboardMetrics(secondPage).orElseThrow());
    }
}

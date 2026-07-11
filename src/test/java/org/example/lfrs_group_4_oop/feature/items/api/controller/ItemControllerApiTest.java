package org.example.lfrs_group_4_oop.feature.items.api.controller;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemMatcherService;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.identity.api.support.AuthTokenService;

import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.items.api.dto.PaginatedResponse;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemControllerApiTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ItemModel itemModel;

    @Mock
    private ItemMatcherService matcherService;

    @Mock
    private ItemDataAggregator itemDataAggregator;

    @Test
    void getItems_WithPagination_ReturnsItemEnvelope() {
        Executor sameThread = Runnable::run;
        ItemApiController controller = new ItemApiController(
                itemRepository,
                categoryRepository,
                itemModel,
                matcherService,
                itemDataAggregator,
                sameThread);

        Item item = new Item();
        item.setId(10);
        item.setTitle("Phone");
        item.setDateReported(LocalDateTime.of(2026, 5, 1, 8, 0));

        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(2), eq(5))).thenReturn(List.of(item));
        when(itemRepository.countWithFilters(any(ItemSearchCriteria.class))).thenReturn(11L);

        ResponseEntity<?> response = controller.getItems(
                "phone", "Lost", 1, 2026, 5, 7, "Court", 2, 5).join();

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertInstanceOf(PaginatedResponse.class, response.getBody());
        PaginatedResponse<?> body = (PaginatedResponse<?>) response.getBody();
        assertEquals(2, body.page());
        assertEquals(5, body.size());
        assertEquals(11L, body.totalItems());
        assertEquals(3, body.totalPages());
        assertEquals(List.of(item), body.items());

        ArgumentCaptor<ItemSearchCriteria> captor = ArgumentCaptor.forClass(ItemSearchCriteria.class);
        verify(itemRepository).searchWithFilters(captor.capture(), eq(2), eq(5));
        assertEquals("phone", captor.getValue().keyword());
        assertEquals("Lost", captor.getValue().status());
        assertEquals(1, captor.getValue().categoryId());
        assertEquals(2026, captor.getValue().year());
        assertEquals(5, captor.getValue().month());
        assertEquals(7, captor.getValue().reporterId());
        assertEquals("Court", captor.getValue().location());
    }

    @Test
    void getDashboardMetrics_ReturnsFilteredMetrics() {
        Executor sameThread = Runnable::run;
        ItemApiController controller = new ItemApiController(
                itemRepository,
                categoryRepository,
                itemModel,
                matcherService,
                itemDataAggregator,
                sameThread);
        DashboardMetrics metrics = new DashboardMetrics(3, 3, 0, 0, 0);
        when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class))).thenReturn(metrics);

        ResponseEntity<DashboardMetrics> response = controller.getDashboardMetrics(
                "phone", "Lost", 1, 2026, 5, 7, "Kubos and Leon Arcillas").join();

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(metrics, response.getBody());

        ArgumentCaptor<ItemSearchCriteria> captor = ArgumentCaptor.forClass(ItemSearchCriteria.class);
        verify(itemRepository).countMetricsWithFilters(captor.capture());
        assertEquals("phone", captor.getValue().keyword());
        assertEquals("Lost", captor.getValue().status());
        assertEquals(1, captor.getValue().categoryId());
        assertEquals(2026, captor.getValue().year());
        assertEquals(5, captor.getValue().month());
        assertEquals(7, captor.getValue().reporterId());
        assertEquals("Kubos and Leon Arcillas", captor.getValue().location());
    }

    @Test
    void updateItem_UpdatesFullItemAndReturnsReloadedItem() {
        Executor sameThread = Runnable::run;
        ItemApiController controller = new ItemApiController(
                itemRepository,
                categoryRepository,
                itemModel,
                matcherService,
                itemDataAggregator,
                sameThread);

        Item request = new Item();
        request.setId(15);
        request.setTitle("Updated Report");
        request.setDescription("Updated description");
        request.setCategoryId(4);
        request.setLocation("Court");
        request.setStatus("Found");
        request.setReporterId(9);
        request.setDateReported(LocalDateTime.of(2026, 4, 5, 11, 0));

        Item reloaded = new Item();
        reloaded.setId(15);
        reloaded.setTitle("Updated Report");
        when(itemRepository.findById(15)).thenReturn(reloaded);

        String token = new AuthTokenService().issueToken(
                new User(1, "Admin", "admin@example.com", "not-used", UserModel.ROLE_ADMIN));
        ResponseEntity<Item> response = controller.updateItem(request, "Bearer " + token, null);

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertSame(reloaded, response.getBody());
        verify(itemRepository).update(request);
        verify(itemRepository).findById(15);
    }
}

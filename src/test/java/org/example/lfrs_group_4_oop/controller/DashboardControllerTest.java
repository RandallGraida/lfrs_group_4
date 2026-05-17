package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.service.ReportService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DashboardControllerTest {

    private DashboardController dashboardController;

    @Mock
    private ReportService reportService;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemDataAggregator itemDataAggregator;

    @Mock
    private CategoryRepository categoryRepository;

    private Label welcomeLabel;
    private Label totalReportsLabel;
    private Label lostItemsLabel;
    private Label foundItemsLabel;
    private Label claimedLabel;
    private Label unclaimedLabel;
    private TableView<ItemDisplayDto> itemTable;
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private VBox filterPanel;
    private ComboBox<Category> categoryFilter;
    private ComboBox<Integer> yearFilter;
    private ComboBox<String> monthFilter;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }
        latch.await();
    }

    @BeforeEach
    void setUp() throws Exception {
        dashboardController = new DashboardController();
        
        welcomeLabel = new Label();
        totalReportsLabel = new Label();
        lostItemsLabel = new Label();
        foundItemsLabel = new Label();
        claimedLabel = new Label();
        unclaimedLabel = new Label();
        itemTable = new TableView<>();
        searchField = new TextField();
        statusFilter = new ComboBox<>();
        filterPanel = new VBox();
        categoryFilter = new ComboBox<>();
        yearFilter = new ComboBox<>();
        monthFilter = new ComboBox<>();

        setPrivateField(dashboardController, "welcomeLabel", welcomeLabel);
        setPrivateField(dashboardController, "totalReportsLabel", totalReportsLabel);
        setPrivateField(dashboardController, "lostItemsLabel", lostItemsLabel);
        setPrivateField(dashboardController, "foundItemsLabel", foundItemsLabel);
        setPrivateField(dashboardController, "claimedLabel", claimedLabel);
        setPrivateField(dashboardController, "unclaimedLabel", unclaimedLabel);
        setPrivateField(dashboardController, "itemTable", itemTable);
        setPrivateField(dashboardController, "searchField", searchField);
        setPrivateField(dashboardController, "statusFilter", statusFilter);
        setPrivateField(dashboardController, "filterPanel", filterPanel);
        setPrivateField(dashboardController, "categoryFilter", categoryFilter);
        setPrivateField(dashboardController, "yearFilter", yearFilter);
        setPrivateField(dashboardController, "monthFilter", monthFilter);
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testSetDependencies_AdminFlow() {
        // Arrange
        User adminUser = new User();
        adminUser.setName("Admin");
        adminUser.setRole("Administrator");

        when(reportService.calculateMetrics(anyList())).thenReturn(new org.example.lfrs_group_4_oop.dto.DashboardMetrics(10L, 0L, 0L, 0L, 0L));
        when(itemRepository.searchWithFilters(any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(itemDataAggregator.aggregateList(anyList())).thenReturn(Collections.emptyList());

        // Act
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, adminUser);

        // Assert
        assertEquals("10", totalReportsLabel.getText());
        verify(itemRepository, org.mockito.Mockito.atLeastOnce()).searchWithFilters(any(), any(), any(), any(), any(), any());
        verify(itemDataAggregator).aggregateList(anyList());
    }

    @Test
    void testSetDependencies_UserFlow() {
        // Arrange
        User standardUser = new User();
        standardUser.setName("User");
        standardUser.setRole("Standard User");

        when(reportService.calculateMetrics(anyList())).thenReturn(new org.example.lfrs_group_4_oop.dto.DashboardMetrics(5L, 0L, 0L, 0L, 0L));
        when(itemRepository.searchWithFilters(any(), any(), any(), any(), any(), any())).thenReturn(Collections.emptyList());
        when(itemDataAggregator.aggregateList(anyList())).thenReturn(Collections.emptyList());

        // Act
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, standardUser);

        // Assert
        assertEquals("5", totalReportsLabel.getText());
        verify(reportService, org.mockito.Mockito.atLeastOnce()).calculateMetrics(anyList());
        verify(itemRepository, org.mockito.Mockito.atLeastOnce()).searchWithFilters(any(), any(), any(), any(), any(), any());
    }

    @Test
    void testOnPerformSearchClick() {
        // Arrange
        User user = new User();
        user.setRole("Standard User");
        
        searchField.setText("Phone");
        statusFilter.setValue("Lost");
        
        Item item = new Item();
        item.setDescription("Phone");
        item.setStatus("Lost");
        List<Item> items = List.of(item);
        
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(1)
                .title("Lost Phone")
                .description("Phone")
                .imagePath(null)
                .categoryName("Electronics")
                .status("Lost")
                .location("Library")
                .rawDate(LocalDateTime.now())
                .build();
        
        when(reportService.calculateMetrics(anyList())).thenReturn(new org.example.lfrs_group_4_oop.dto.DashboardMetrics(1L, 0L, 0L, 0L, 0L));
        when(itemRepository.searchWithFilters(any(), any(), any(), any(), any(), any())).thenReturn(items);
        when(itemDataAggregator.aggregateList(anyList())).thenReturn(List.of(dto));

        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, user);

        // Act
        searchField.setText("Phone");
        statusFilter.setValue("Lost");
        dashboardController.onPerformSearchClick();

        // Assert
        assertEquals(1, itemTable.getItems().size());
        assertEquals("Phone", itemTable.getItems().get(0).getDescription());
        verify(itemRepository, org.mockito.Mockito.atLeastOnce()).searchWithFilters("Phone", "Lost", null, null, null, null);
    }

    @Test
    void testLoadItemTable() {
        // Arrange
        User adminUser = new User();
        adminUser.setRole("Administrator");

        Item item = new Item();
        item.setDescription("Keys");
        List<Item> items = List.of(item);

        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(1)
                .title("Lost Keys")
                .description("Keys")
                .imagePath(null)
                .categoryName("Electronics")
                .status("LOST")
                .location("Library")
                .rawDate(LocalDateTime.now())
                .build();
        List<ItemDisplayDto> dtos = List.of(dto);

        when(reportService.calculateMetrics(anyList())).thenReturn(new org.example.lfrs_group_4_oop.dto.DashboardMetrics(1L, 0L, 0L, 0L, 0L));
        when(itemRepository.searchWithFilters(any(), any(), any(), any(), any(), any())).thenReturn(items);
        when(itemDataAggregator.aggregateList(anyList())).thenReturn(dtos);

        // Act
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, adminUser);

        // Assert
        ObservableList<ItemDisplayDto> tableItems = itemTable.getItems();
        assertEquals(1, tableItems.size());
        assertEquals("Keys", tableItems.get(0).getDescription());
    }
}


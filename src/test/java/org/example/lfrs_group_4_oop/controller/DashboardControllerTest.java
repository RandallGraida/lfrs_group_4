package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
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

    private Label welcomeLabel;
    private VBox adminOverview;
    private VBox standardView;
    private Label totalReportsLabel;
    private Label lostItemsLabel;
    private Label foundItemsLabel;
    private Label claimedLabel;
    private Label unclaimedLabel;
    private TableView<ItemDisplayDto> itemTable;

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
        adminOverview = new VBox();
        standardView = new VBox();
        totalReportsLabel = new Label();
        lostItemsLabel = new Label();
        foundItemsLabel = new Label();
        claimedLabel = new Label();
        unclaimedLabel = new Label();
        itemTable = new TableView<>();

        setPrivateField(dashboardController, "welcomeLabel", welcomeLabel);
        setPrivateField(dashboardController, "adminOverview", adminOverview);
        setPrivateField(dashboardController, "standardView", standardView);
        setPrivateField(dashboardController, "totalReportsLabel", totalReportsLabel);
        setPrivateField(dashboardController, "lostItemsLabel", lostItemsLabel);
        setPrivateField(dashboardController, "foundItemsLabel", foundItemsLabel);
        setPrivateField(dashboardController, "claimedLabel", claimedLabel);
        setPrivateField(dashboardController, "unclaimedLabel", unclaimedLabel);
        setPrivateField(dashboardController, "itemTable", itemTable);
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

        when(reportService.getTotalReports()).thenReturn(10L);
        when(itemRepository.findAll()).thenReturn(Collections.emptyList());
        when(itemDataAggregator.aggregateList(anyList())).thenReturn(Collections.emptyList());

        // Act
        dashboardController.setDependencies(reportService, itemRepository, itemDataAggregator, adminUser);

        // Assert
        assertTrue(adminOverview.isVisible());
        assertFalse(standardView.isVisible());
        assertEquals("10", totalReportsLabel.getText());
        verify(itemRepository).findAll();
        verify(itemDataAggregator).aggregateList(anyList());
    }

    @Test
    void testSetDependencies_UserFlow() {
        // Arrange
        User standardUser = new User();
        standardUser.setName("User");
        standardUser.setRole("Standard User");

        // Act
        dashboardController.setDependencies(reportService, itemRepository, itemDataAggregator, standardUser);

        // Assert
        assertFalse(adminOverview.isVisible());
        assertTrue(standardView.isVisible());
        verifyNoInteractions(reportService);
        verifyNoInteractions(itemRepository);
    }

    @Test
    void testLoadItemTable() {
        // Arrange
        User adminUser = new User();
        adminUser.setRole("Administrator");

        Item item = new Item();
        item.setDescription("Keys");
        List<Item> items = List.of(item);

        ItemDisplayDto dto = new ItemDisplayDto(1, "Keys", "Electronics", "LOST", "Library", LocalDateTime.now());
        List<ItemDisplayDto> dtos = List.of(dto);

        when(itemRepository.findAll()).thenReturn(items);
        when(itemDataAggregator.aggregateList(items)).thenReturn(dtos);

        // Act
        dashboardController.setDependencies(reportService, itemRepository, itemDataAggregator, adminUser);

        // Assert
        ObservableList<ItemDisplayDto> tableItems = itemTable.getItems();
        assertEquals(1, tableItems.size());
        assertEquals("Keys", tableItems.get(0).getDescription());
    }
}

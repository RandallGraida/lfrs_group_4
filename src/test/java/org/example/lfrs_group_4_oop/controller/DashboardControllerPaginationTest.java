package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DashboardControllerPaginationTest {

    private DashboardController dashboardController;

    @Mock
    private ReportService reportService;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ItemDataAggregator itemDataAggregator;

    @Mock
    private CategoryRepository categoryRepository;

    private TableView<ItemDisplayDto> itemTable;
    private ComboBox<Integer> pageSizeComboBox;
    private Button firstPageButton;
    private Button prevPageButton;
    private Button nextPageButton;
    private Button lastPageButton;
    private Label pageLabel;
    private Label totalItemsLabel;

    // Additional controls required by setupView and search logic
    private Label welcomeLabel;
    private Label totalReportsLabel;
    private Label lostItemsLabel;
    private Label foundItemsLabel;
    private Label claimedLabel;
    private Label unclaimedLabel;
    private TextField searchField;
    private ComboBox<String> statusFilter;
    private ComboBox<org.example.lfrs_group_4_oop.entity.Category> categoryFilter;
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

        // Initialize FX controls
        itemTable = new TableView<>();
        pageSizeComboBox = new ComboBox<>();
        firstPageButton = new Button();
        prevPageButton = new Button();
        nextPageButton = new Button();
        lastPageButton = new Button();
        pageLabel = new Label();
        totalItemsLabel = new Label();

        welcomeLabel = new Label();
        totalReportsLabel = new Label();
        lostItemsLabel = new Label();
        foundItemsLabel = new Label();
        claimedLabel = new Label();
        unclaimedLabel = new Label();
        searchField = new TextField();
        statusFilter = new ComboBox<>();
        categoryFilter = new ComboBox<>();
        yearFilter = new ComboBox<>();
        monthFilter = new ComboBox<>();

        // Inject fields via reflection
        setPrivateField(dashboardController, "itemTable", itemTable);
        setPrivateField(dashboardController, "pageSizeComboBox", pageSizeComboBox);
        setPrivateField(dashboardController, "firstPageButton", firstPageButton);
        setPrivateField(dashboardController, "prevPageButton", prevPageButton);
        setPrivateField(dashboardController, "nextPageButton", nextPageButton);
        setPrivateField(dashboardController, "lastPageButton", lastPageButton);
        setPrivateField(dashboardController, "pageLabel", pageLabel);
        setPrivateField(dashboardController, "totalItemsLabel", totalItemsLabel);

        setPrivateField(dashboardController, "welcomeLabel", welcomeLabel);
        setPrivateField(dashboardController, "totalReportsLabel", totalReportsLabel);
        setPrivateField(dashboardController, "lostItemsLabel", lostItemsLabel);
        setPrivateField(dashboardController, "foundItemsLabel", foundItemsLabel);
        setPrivateField(dashboardController, "claimedLabel", claimedLabel);
        setPrivateField(dashboardController, "unclaimedLabel", unclaimedLabel);
        setPrivateField(dashboardController, "searchField", searchField);
        setPrivateField(dashboardController, "statusFilter", statusFilter);
        setPrivateField(dashboardController, "categoryFilter", categoryFilter);
        setPrivateField(dashboardController, "yearFilter", yearFilter);
        setPrivateField(dashboardController, "monthFilter", monthFilter);
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    private Object getPrivateField(Object object, String fieldName) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(object);
    }

    @Test
    void testPaginationInitialSetupAndPageSizeChange() throws Exception {
        // Arrange: Prepare 25 mock items
        User user = new User();
        user.setRole("Standard User");

        List<Item> mockItems = new ArrayList<>();
        List<ItemDisplayDto> mockDtos = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            mockItems.add(new Item());
            mockDtos.add(new ItemDisplayDto.Builder()
                    .id(i)
                    .title("Item " + i)
                    .description("Desc " + i)
                    .categoryName("Electronics")
                    .status("Lost")
                    .location("Lab")
                    .rawDate(LocalDateTime.now())
                    .build());
        }

        when(reportService.calculateMetrics(anyList())).thenReturn(new org.example.lfrs_group_4_oop.dto.DashboardMetrics(25L, 0L, 0L, 0L, 0L));
        when(itemRepository.searchWithFilters(any(), any(), any(), any(), any(), any())).thenReturn(mockItems);
        when(itemDataAggregator.aggregateList(anyList())).thenReturn(mockDtos);

        // Act: Load dependencies & trigger initialization
        dashboardController.initialize();
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, user);

        // Assert 1: Default page size is 10, currentPage is 1, totalPages is 3
        assertEquals(10, getPrivateField(dashboardController, "pageSize"));
        assertEquals(1, getPrivateField(dashboardController, "currentPage"));
        assertEquals(3, getPrivateField(dashboardController, "totalPages"));
        assertEquals("Page 1 of 3", pageLabel.getText());
        assertEquals("Total Records: 25", totalItemsLabel.getText());
        assertTrue(firstPageButton.isDisable());
        assertTrue(prevPageButton.isDisable());
        assertFalse(nextPageButton.isDisable());
        assertFalse(lastPageButton.isDisable());

        // Verify only first 10 items are rendered
        ObservableList<ItemDisplayDto> tableItems = itemTable.getItems();
        assertEquals(10, tableItems.size());
        assertEquals("Item 1", tableItems.get(0).getTitle());
        assertEquals("Item 10", tableItems.get(9).getTitle());

        // Act 2: Advance to page 2
        dashboardController.onNextPageClick();

        // Assert 2: We are on page 2
        assertEquals(2, getPrivateField(dashboardController, "currentPage"));
        assertEquals("Page 2 of 3", pageLabel.getText());
        assertFalse(firstPageButton.isDisable());
        assertFalse(prevPageButton.isDisable());
        assertFalse(nextPageButton.isDisable());
        assertFalse(lastPageButton.isDisable());

        tableItems = itemTable.getItems();
        assertEquals(10, tableItems.size());
        assertEquals("Item 11", tableItems.get(0).getTitle());
        assertEquals("Item 20", tableItems.get(9).getTitle());

        // Act 3: Advance to last page
        dashboardController.onLastPageClick();

        // Assert 3: We are on page 3 (last page with remaining 5 items)
        assertEquals(3, getPrivateField(dashboardController, "currentPage"));
        assertEquals("Page 3 of 3", pageLabel.getText());
        assertFalse(firstPageButton.isDisable());
        assertFalse(prevPageButton.isDisable());
        assertTrue(nextPageButton.isDisable());
        assertTrue(lastPageButton.isDisable());

        tableItems = itemTable.getItems();
        assertEquals(5, tableItems.size());
        assertEquals("Item 21", tableItems.get(0).getTitle());
        assertEquals("Item 25", tableItems.get(4).getTitle());

        // Act 4: Return to first page
        dashboardController.onFirstPageClick();
        assertEquals(1, getPrivateField(dashboardController, "currentPage"));
        assertEquals("Item 1", itemTable.getItems().get(0).getTitle());

        // Act 5: Change Page Size to 25
        pageSizeComboBox.setValue(25);
        pageSizeComboBox.getOnAction().handle(new javafx.event.ActionEvent());
        
        // Assert 5: Total pages resets to 1, all 25 items are displayed on page 1
        assertEquals(25, getPrivateField(dashboardController, "pageSize"));
        assertEquals(1, getPrivateField(dashboardController, "currentPage"));
        assertEquals(1, getPrivateField(dashboardController, "totalPages"));
        assertEquals("Page 1 of 1", pageLabel.getText());
        assertTrue(firstPageButton.isDisable());
        assertTrue(prevPageButton.isDisable());
        assertTrue(nextPageButton.isDisable());
        assertTrue(lastPageButton.isDisable());
        assertEquals(25, itemTable.getItems().size());
    }
}

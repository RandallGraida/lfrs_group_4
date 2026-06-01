package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.dto.ItemSearchCriteria;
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
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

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
    private Button aiSearchButton;
    private VBox chatPanel;
    private VBox chatMessages;
    private TextField chatInputField;
    private Button chatSendButton;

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
        aiSearchButton = new Button("AI Search");
        chatPanel = new VBox();
        chatMessages = new VBox();
        chatInputField = new TextField();
        chatSendButton = new Button("Send");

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
        setPrivateField(dashboardController, "aiSearchButton", aiSearchButton);
        setPrivateField(dashboardController, "chatPanel", chatPanel);
        setPrivateField(dashboardController, "chatMessages", chatMessages);
        setPrivateField(dashboardController, "chatInputField", chatInputField);
        setPrivateField(dashboardController, "chatSendButton", chatSendButton);

        org.example.lfrs_group_4_oop.util.ClientCacheService.invalidateDashboardPages();
        org.example.lfrs_group_4_oop.util.ClientCacheService.invalidateCategories();
        lenient().when(categoryRepository.findAll()).thenReturn(Collections.emptyList());
        lenient().when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(0, 0, 0, 0, 0));
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    private void waitForFx(BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (System.nanoTime() < deadline) {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.runLater(latch::countDown);
            assertTrue(latch.await(1, TimeUnit.SECONDS));
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(20);
        }
        fail("Timed out waiting for JavaFX async update.");
    }

    @Test
    void testSetDependencies_AdminFlow() throws Exception {
        // Arrange
        User adminUser = new User();
        adminUser.setName("Admin");
        adminUser.setRole("Administrator");

        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10))).thenReturn(Collections.emptyList());
        when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(10, 4, 3, 2, 3));

        // Act
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, adminUser);
        waitForFx(() -> "10".equals(totalReportsLabel.getText()));

        // Assert
        assertEquals("10", totalReportsLabel.getText());
        verify(itemRepository).searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10));
    }

    @Test
    void testSetDependencies_UserFlow() throws Exception {
        // Arrange
        User standardUser = new User();
        standardUser.setName("User");
        standardUser.setRole("Standard User");

        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10))).thenReturn(Collections.emptyList());
        when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(5, 2, 2, 1, 2));

        // Act
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, standardUser);
        waitForFx(() -> "5".equals(totalReportsLabel.getText()));

        // Assert
        assertEquals("5", totalReportsLabel.getText());
        verify(itemRepository).searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10));
    }

    @Test
    void testOnPerformSearchClick() throws Exception {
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
        
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10))).thenReturn(items);
        when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(1, 1, 0, 0, 0));

        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, user);

        // Act
        searchField.setText("Phone");
        statusFilter.setValue("Lost");
        dashboardController.onPerformSearchClick();
        waitForFx(() -> itemTable.getItems().size() == 1);

        // Assert
        assertEquals(1, itemTable.getItems().size());
        assertEquals("Phone", itemTable.getItems().get(0).getDescription());
        assertEquals("1", totalReportsLabel.getText());
        assertEquals("1", lostItemsLabel.getText());
        assertEquals("0", foundItemsLabel.getText());
        assertEquals("0", claimedLabel.getText());
        assertEquals("0", unclaimedLabel.getText());
        verify(itemRepository, org.mockito.Mockito.atLeastOnce())
                .searchWithFilters(argThat(criteria ->
                        "Phone".equals(criteria.keyword()) && "Lost".equals(criteria.status())), eq(1), eq(10));
    }

    @Test
    void testLoadItemTable() throws Exception {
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

        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10))).thenReturn(items);
        when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(1, 1, 0, 0, 0));

        // Act
        dashboardController.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, adminUser);
        waitForFx(() -> itemTable.getItems().size() == 1);

        // Assert
        ObservableList<ItemDisplayDto> tableItems = itemTable.getItems();
        assertEquals(1, tableItems.size());
        assertEquals("Keys", tableItems.get(0).getDescription());
    }

    @Test
    void onAiSearchClick_AppliesParsedFiltersAndReloadsFirstPage() throws Exception {
        User user = new User();
        user.setRole("Administrator");
        Category electronics = new Category(2, "Electronics");
        categoryFilter.setItems(javafx.collections.FXCollections.observableArrayList(
                new Category(null, "All Categories"), electronics));
        yearFilter.setItems(javafx.collections.FXCollections.observableArrayList(null, 2026));
        monthFilter.setItems(javafx.collections.FXCollections.observableArrayList(null, "May"));
        searchField.setText("MacBook found last week");

        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(10))).thenReturn(Collections.emptyList());
        when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(0, 0, 0, 0, 0));
        setPrivateField(dashboardController, "itemRepository", itemRepository);
        setPrivateField(dashboardController, "categoryRepository", categoryRepository);
        setPrivateField(dashboardController, "itemDataAggregator", itemDataAggregator);
        setPrivateField(dashboardController, "currentUser", user);

        setPrivateField(dashboardController, "aiSearchClient",
                (java.util.function.Function<String, ItemSearchCriteria>) _ ->
                        new ItemSearchCriteria("MacBook", "Found", 2, 2026, 5, 99));

        dashboardController.onAiSearchClick();
        waitForFx(() -> "MacBook".equals(searchField.getText()) && "Found".equals(statusFilter.getValue()));

        assertEquals(electronics, categoryFilter.getValue());
        assertEquals(2026, yearFilter.getValue());
        assertEquals("May", monthFilter.getValue());
        verify(itemRepository).searchWithFilters(argThat(criteria ->
                "MacBook".equals(criteria.keyword())
                        && "Found".equals(criteria.status())
                        && Integer.valueOf(2).equals(criteria.categoryId())
                        && Integer.valueOf(2026).equals(criteria.year())
                        && Integer.valueOf(5).equals(criteria.month())
                        && criteria.reporterId() == null), eq(1), eq(10));
    }

    @Test
    void onSendChatClick_AppendsUserAndAssistantMessages() throws Exception {
        chatInputField.setText("How do I claim an item?");

        setPrivateField(dashboardController, "aiChatClient",
                (java.util.function.Function<String, String>) _ -> "Bring your student ID and proof of ownership.");

        dashboardController.onSendChatClick();
        waitForFx(() -> chatMessages.getChildren().size() == 3);

        assertTrue(chatInputField.getText().isBlank());
        assertEquals("Send", chatSendButton.getText());
    }
}

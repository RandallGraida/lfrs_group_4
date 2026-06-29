package org.example.lfrs_group_4_oop.feature.reporting.ui;
import org.example.lfrs_group_4_oop.feature.ai.api.service.LocalAiChatService;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.reporting.api.service.ReportService;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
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
    private TextField locationFilter;
    private ComboBox<String> statusFilter;
    private VBox filterPanel;
    private ComboBox<Category> categoryFilter;
    private ComboBox<Integer> yearFilter;
    private ComboBox<String> monthFilter;
    private VBox chatPanel;
    private VBox chatMessages;
    private ScrollPane chatScrollPane;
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
        locationFilter = new TextField("All Locations");
        statusFilter = new ComboBox<>();
        filterPanel = new VBox();
        categoryFilter = new ComboBox<>();
        yearFilter = new ComboBox<>();
        monthFilter = new ComboBox<>();
        chatPanel = new VBox();
        chatMessages = new VBox();
        chatScrollPane = new ScrollPane(chatMessages);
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
        setPrivateField(dashboardController, "locationFilter", locationFilter);
        setPrivateField(dashboardController, "statusFilter", statusFilter);
        setPrivateField(dashboardController, "filterPanel", filterPanel);
        setPrivateField(dashboardController, "categoryFilter", categoryFilter);
        setPrivateField(dashboardController, "yearFilter", yearFilter);
        setPrivateField(dashboardController, "monthFilter", monthFilter);
        setPrivateField(dashboardController, "chatPanel", chatPanel);
        setPrivateField(dashboardController, "chatMessages", chatMessages);
        setPrivateField(dashboardController, "chatScrollPane", chatScrollPane);
        setPrivateField(dashboardController, "chatInputField", chatInputField);
        setPrivateField(dashboardController, "chatSendButton", chatSendButton);

        org.example.lfrs_group_4_oop.feature.reporting.api.support.DashboardCacheService.invalidate();
        org.example.lfrs_group_4_oop.feature.items.api.support.CategoryCacheService.invalidate();
        lenient().when(categoryRepository.findAll()).thenReturn(Collections.emptyList());
        lenient().when(itemRepository.countMetricsWithFilters(any(ItemSearchCriteria.class)))
                .thenReturn(new DashboardMetrics(0, 0, 0, 0, 0));
    }

    @AfterEach
    void resetConnectionMode() {
        org.example.lfrs_group_4_oop.feature.shared.api.util.ConnectionModeService.setOnlineMode(false);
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
        locationFilter.setText("Court");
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
                        "Phone".equals(criteria.keyword())
                                && "Lost".equals(criteria.status())
                                && "Court".equals(criteria.location())), eq(1), eq(10));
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
    void onSendChatClick_AppendsUserAndAssistantMessages() throws Exception {
        chatInputField.setText("How do I claim an item?");

        String assistantResponse = """
                I found 8 possible matching records for a book across all statuses. Since you did not specify if you lost or found an item, I searched Lost, Found, and Claimed records.

                Here are the closest matches I can show:
                - #101 | Java Programming Book | Found | Library | 2026-05-31 09:30 | possible match | Blue cover with handwritten notes inside.
                - #102 | Lost Java Book | Lost | Canteen | 2026-05-30 11:15 | possible match | Owner report mentions a paperback with a torn corner.
                - #103 | Claimed Java Manual | Claimed | Admin Office | 2026-05-28 14:00 | possible match | Already claimed, so it is not currently available.
                """;
        CountDownLatch responseRelease = new CountDownLatch(1);
        setPrivateField(dashboardController, "aiChatClient",
                (java.util.function.Function<String, String>) _ -> {
                    try {
                        responseRelease.await(2, TimeUnit.SECONDS);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                    return assistantResponse;
                });

        dashboardController.onSendChatClick();

        waitForFx(() -> chatMessages.getChildren().size() == 3);
        HBox thinkingRow = (HBox) chatMessages.getChildren().get(2);
        Label thinkingBubble = (Label) thinkingRow.getChildren().getFirst();
        assertEquals("Thinking...", thinkingBubble.getText());
        assertEquals(Double.MAX_VALUE, thinkingRow.getMaxWidth());
        assertEquals(javafx.geometry.Pos.CENTER_LEFT, thinkingRow.getAlignment());

        responseRelease.countDown();
        waitForFx(() -> {
            if (chatMessages.getChildren().size() != 3) {
                return false;
            }
            HBox row = (HBox) chatMessages.getChildren().get(2);
            Label bubble = (Label) row.getChildren().getFirst();
            return assistantResponse.equals(bubble.getText());
        });

        assertTrue(chatInputField.getText().isBlank());
        assertEquals("Send", chatSendButton.getText());

        HBox assistantRow = (HBox) chatMessages.getChildren().get(2);
        Label assistantBubble = (Label) assistantRow.getChildren().getFirst();
        assertEquals(assistantResponse, assistantBubble.getText());
        assertTrue(assistantBubble.isWrapText());
        assertEquals(320.0, assistantBubble.getMaxWidth());
        assertEquals(320.0, assistantBubble.getPrefWidth());
        assertEquals(Region.USE_PREF_SIZE, assistantBubble.getMinHeight());
        assertTrue(assistantBubble.getStyleClass().contains("chat-message-ai"));
        assertEquals(Double.MAX_VALUE, assistantRow.getMaxWidth());
        assertEquals(javafx.geometry.Pos.CENTER_LEFT, assistantRow.getAlignment());
        assertEquals(1.0, chatScrollPane.getVvalue());

        HBox userRow = (HBox) chatMessages.getChildren().get(1);
        assertEquals(Double.MAX_VALUE, userRow.getMaxWidth());
        assertEquals(javafx.geometry.Pos.CENTER_RIGHT, userRow.getAlignment());
    }

    @Test
    void onSendChatClick_WhenOnlineAssistantFails_ShowsLocalFallback() throws Exception {
        org.example.lfrs_group_4_oop.feature.shared.api.util.ConnectionModeService.setOnlineMode(true);
        chatInputField.setText("I lost a wallet near the court");

        Item item = new Item();
        item.setTitle("Brown Wallet");
        item.setDescription("Brown leather wallet");
        item.setStatus("Found");
        item.setLocation("Court");
        when(itemRepository.findAll()).thenReturn(List.of(item));

        setPrivateField(dashboardController, "localAiChatService",
                new org.example.lfrs_group_4_oop.feature.ai.api.service.LocalAiChatService(itemRepository));
        setPrivateField(dashboardController, "aiChatClient",
                (java.util.function.Function<String, String>) _ -> {
                    throw new RuntimeException("POST Request failed: request timed out");
                });

        dashboardController.onSendChatClick();

        waitForFx(() -> {
            if (chatMessages.getChildren().size() != 3) {
                return false;
            }
            HBox row = (HBox) chatMessages.getChildren().get(2);
            Label bubble = (Label) row.getChildren().getFirst();
            return bubble.getText().contains("Online assistant timed out")
                    && bubble.getText().contains("Brown Wallet");
        });

        HBox assistantRow = (HBox) chatMessages.getChildren().get(2);
        Label assistantBubble = (Label) assistantRow.getChildren().getFirst();
        assertTrue(assistantBubble.getText().contains("Showing local records instead"));
        assertTrue(assistantBubble.getText().contains("Court"));
        assertEquals("Send", chatSendButton.getText());
    }
}

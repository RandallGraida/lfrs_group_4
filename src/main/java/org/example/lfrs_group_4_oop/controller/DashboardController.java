package org.example.lfrs_group_4_oop.controller;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Popup;
import javafx.util.Duration;
import javafx.util.StringConverter;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.dto.DashboardQueryState;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.dto.StatusTrend;
import org.example.lfrs_group_4_oop.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.MapZone;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.service.LocalAiChatService;
import org.example.lfrs_group_4_oop.service.ReportService;
import org.example.lfrs_group_4_oop.util.ClientCacheService;
import org.example.lfrs_group_4_oop.util.ConnectionModeService;
import org.example.lfrs_group_4_oop.util.FxAsync;
import org.example.lfrs_group_4_oop.util.HttpClientUtils;

import java.awt.event.ActionEvent;
import java.time.Year;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.logging.Logger;

/**
 * Controller responsible for orchestrating the main lost and found dashboard.
 * This class coordinates the dashboard interactions, providing role-based views
 * (context-aware columns and administrative overviews), complex multi-filter
 * database search queries, Month-over-Month (MoM) trend indicator cards, and a
 * high-performance client-side TableView pagination toolbar supporting large datasets.
 */
public class DashboardController {

    private static final Logger LOGGER = Logger.getLogger(DashboardController.class.getName());
    private static final String STYLE_ACTIVE = "active";
    private static final int CHAT_BUBBLE_MAX_WIDTH = 320;
    private static final String ALL_LOCATIONS = "All Locations";

    @FXML
    private Label welcomeLabel;

    @FXML
    private HBox welcomeContainer;

    @FXML
    private Label totalReportsLabel;

    @FXML
    private Label lostItemsLabel;

    @FXML
    private Label foundItemsLabel;

    @FXML
    private Label claimedLabel;

    @FXML
    private Label unclaimedLabel;

    @FXML
    private Label totalTrendLabel;

    @FXML
    private Label lostTrendLabel;

    @FXML
    private Label foundTrendLabel;

    @FXML
    private Label claimedTrendLabel;

    @FXML
    private Label unclaimedTrendLabel;

    @FXML
    private TableView<ItemDisplayDto> itemTable;

    @FXML
    private TableColumn<ItemDisplayDto, String> titleColumn;

    @FXML
    private TableColumn<ItemDisplayDto, String> statusColumn;

    @FXML
    private TableColumn<ItemDisplayDto, String> dateColumn;

    @FXML
    private TableColumn<ItemDisplayDto, String> reportedByColumn;

    @FXML
    private TextField searchField;

    @FXML
    private TextField locationFilter;

    @FXML
    private VBox filterPanel;

    @FXML
    private ComboBox<String> statusFilter;

    @FXML
    private ComboBox<Category> categoryFilter;

    @FXML
    private ComboBox<Integer> yearFilter;

    @FXML
    private ComboBox<String> monthFilter;

    @FXML
    private Button searchButton;

    @FXML
    private Button chatbotToggleButton;

    @FXML
    private VBox chatPanel;

    @FXML
    private VBox chatMessages;

    @FXML
    private ScrollPane chatScrollPane;

    @FXML
    private TextField chatInputField;

    @FXML
    private Button chatSendButton;

    @FXML
    private Label chatTitleLabel;

    @FXML
    @SuppressWarnings("unused")
    private Button navDashboard;

    @FXML
    @SuppressWarnings("unused")
    private Button navMyReports;

    @FXML
    @SuppressWarnings("unused")
    private Button navReport;

    @FXML
    private ImageView headerAvatar;

    @FXML
    private ComboBox<Integer> pageSizeComboBox;

    @FXML
    private Button firstPageButton;

    @FXML
    private Button prevPageButton;

    @FXML
    private Label pageLabel;

    @FXML
    private Button nextPageButton;

    @FXML
    private Button lastPageButton;

    @FXML
    private Label totalItemsLabel;

    private int currentPage = 1;

    private int pageSize = 10;

    private int totalPages = 1;

    private long totalItems = 0;

    private final AtomicLong latestSearchToken = new AtomicLong();

    private DashboardQueryState activeQueryState;

    private ReportService reportService;

    private ItemRepository itemRepository;

    private CategoryRepository categoryRepository;

    private ItemDataAggregator itemDataAggregator;

    private User currentUser;

    private boolean isMyReportsView = false;

    private boolean chatPanelOpen = false;

    private boolean chatSeeded = false;

    private boolean chatWaiting = false;

    private Function<String, String> aiChatClient = HttpClientUtils::postChat;

    private LocalAiChatService localAiChatService;

    /**
     * Default constructor required for JavaFX FXML Loader instantiation.
     * Ensures strict SonarQube static compliance by documenting explicitly.
     */
    public DashboardController() {
        // Required default constructor for JavaFX FXML Loader
    }

    /**
     * Configures the dashboard mode to display either all reports or only the user's reports.
     * Toggles welcome containers, contextual columns, and updates global navigation links.
     *
     * @param isMyReportsView True to lock view to current user reports, false for admin overview.
     */
    public void setMyReportsMode(boolean isMyReportsView) {
        if (this.isMyReportsView != isMyReportsView) {
            ClientCacheService.invalidateDashboardPages();
        }
        this.isMyReportsView = isMyReportsView;

        if (welcomeContainer != null) {
            welcomeContainer.setVisible(!isMyReportsView);
            welcomeContainer.setManaged(!isMyReportsView);
        }

        if (isMyReportsView && currentUser != null) {
            welcomeLabel.setText("My Reports - " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        }

        if (reportedByColumn != null) {
            reportedByColumn.setVisible(!isMyReportsView);
        }

        updateNavStyles();
        refreshMetrics();
    }

    /**
     * Updates navigation link CSS style classes to reflect the currently active view mode.
     */
    private void updateNavStyles() {
        if (navDashboard != null && navMyReports != null) {
            navDashboard.getStyleClass().removeAll(STYLE_ACTIVE);
            navMyReports.getStyleClass().removeAll(STYLE_ACTIVE);
            if (navReport != null) navReport.getStyleClass().removeAll(STYLE_ACTIVE);

            if (isMyReportsView) {
                navMyReports.getStyleClass().add(STYLE_ACTIVE);
            } else {
                navDashboard.getStyleClass().add(STYLE_ACTIVE);
            }
        }
    }

    /**
     * FXML Lifecycle method triggered automatically after FXML nodes are loaded.
     * Configures navigation tab classes, drop-down filters, double-click row triggers,
     * and dynamic table cell styling factories.
     */
    @FXML
    public void initialize() {
        updateNavStyles();
        setupFilters();
        setupTableInteraction();
        configureTableColumns();
        setupAiControls();
    }

    /**
     * Prepopulates drop-down sizes and registers action listeners for page limits.
     */
    private void setupFilters() {
        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList("All", "Lost", "Found", "Claimed"));
        }

        if (pageSizeComboBox != null) {
            pageSizeComboBox.setItems(FXCollections.observableArrayList(10, 25, 50, 100));
            pageSizeComboBox.setValue(10);
            pageSizeComboBox.setOnAction(_ -> {
                pageSize = pageSizeComboBox.getValue();
                loadDashboardPage(1);
            });
        }

        if (searchButton != null) {
            org.example.lfrs_group_4_oop.util.AnimationUtils.makeTactile(searchButton);
        }

        if (locationFilter != null) {
            locationFilter.setEditable(false);
            locationFilter.setText(ALL_LOCATIONS);
            locationFilter.setOnMouseClicked(_ -> openLocationPicker());
        }
    }

    private void setupAiControls() {
        if (chatbotToggleButton != null) {
            org.example.lfrs_group_4_oop.util.AnimationUtils.makeTactile(chatbotToggleButton);
        }
        if (chatSendButton != null) {
            org.example.lfrs_group_4_oop.util.AnimationUtils.makeTactile(chatSendButton);
        }
        if (chatInputField != null) {
            chatInputField.setOnAction(_ -> onSendChatClick());
        }
    }

    /**
     * Registers mouse click handlers for TableView rows.
     * double-clicking an active row opens the item detailed details window.
     */
    private void setupTableInteraction() {
        if (itemTable != null) {
            itemTable.setRowFactory(tv -> {
                TableRow<ItemDisplayDto> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2 && (!row.isEmpty())) {
                        ItemDisplayDto rowData = row.getItem();

                        // FIXED: Changed selectedItem to rowData
                        SceneManager.showItemDetails(rowData, currentUser);
                    }
                });
                return row;
            });
        }
    }
    /**
     * Configures cell styling factories to customize column renderings (e.g. status badges).
     */
    private void configureTableColumns() {
        if (titleColumn != null) {
            titleColumn.setCellFactory(_ -> createTitleCell());
        }

        if (statusColumn != null) {
            statusColumn.setCellFactory(_ -> createStatusCell());
        }

        if (dateColumn != null) {
            dateColumn.setCellFactory(_ -> createDateCell());
        }
    }

    /**
     * Creates custom cells with bold text styling for the item title column.
     *
     * @return TableCell configured with title style.
     */
    private TableCell<ItemDisplayDto, String> createTitleCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: -fx-color-text-primary;");
                }
            }
        };
    }

    /**
     * Creates custom cells configured with dynamic pill badges for the item status column.
     *
     * @return TableCell displaying a colored status badge.
     */
    private TableCell<ItemDisplayDto, String> createStatusCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item);
                    badge.setStyle("-fx-font-weight: bold; -fx-padding: 4 10; -fx-background-radius: 12;");
                    applyStatusBadgeStyle(badge, item);
                    setGraphic(badge);
                    setText(null);
                }
            }
        };
    }

    /**
     * Applies dynamic CSS background fills to status badges based on the item state.
     *
     * @param badge  The label representing the status badge.
     * @param status The string representing the status value (e.g., Lost, Found, Claimed).
     */
    private void applyStatusBadgeStyle(Label badge, String status) {
        String baseStyle = badge.getStyle();
        if ("Lost".equalsIgnoreCase(status)) {
            badge.setStyle(baseStyle + "-fx-background-color: -fx-brand-red; -fx-text-fill: white;");
        } else if ("Found".equalsIgnoreCase(status)) {
            badge.setStyle(baseStyle + "-fx-background-color: -fx-status-found; -fx-text-fill: white;");
        } else if ("Claimed".equalsIgnoreCase(status)) {
            badge.setStyle(baseStyle + "-fx-background-color: -fx-status-claimed; -fx-text-fill: white;");
        } else {
            badge.setStyle(baseStyle + "-fx-background-color: -fx-brand-yellow; -fx-text-fill: white;");
        }
    }

    /**
     * Creates custom cell styling factories for the date column.
     *
     * @return TableCell configured with date formatting style.
     */
    private TableCell<ItemDisplayDto, String> createDateCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: -fx-color-text-secondary;");
                }
            }
        };
    }

    /**
     * Injects dependencies and initializes the active dashboard view.
     *
     * @param reportService      Business logic service handles trends and dashboard counts.
     * @param itemRepository     Repository coordinating database writes and filters.
     * @param categoryRepository Repository coordinating categories search.
     * @param itemDataAggregator Aggregator helper creating display DTO elements.
     * @param currentUser        The currently active session user.
     */
    public void setDependencies(ReportService reportService,
                                ItemRepository itemRepository,
                                CategoryRepository categoryRepository,
                                ItemDataAggregator itemDataAggregator,
                                User currentUser) {
        this.reportService = reportService;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.itemDataAggregator = itemDataAggregator;
        this.currentUser = currentUser;
        this.localAiChatService = new LocalAiChatService(itemRepository);
        configureAiChatClient();

        org.example.lfrs_group_4_oop.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        populateFilters();
        setupView();
    }

    private void configureAiChatClient() {
        if (ConnectionModeService.isOfflineMode() && localAiChatService != null) {
            aiChatClient = localAiChatService::chat;
        } else {
            aiChatClient = HttpClientUtils::postChat;
        }
        if (chatTitleLabel != null) {
            chatTitleLabel.setText(ConnectionModeService.isOnlineMode()
                    ? "AI Assistant (Online)"
                    : "AI Assistant (Offline)");
        }
    }

    /**
     * Populates ComboBox filter options (Categories, Years, and Month details) from repositories.
     */
    private void populateFilters() {
        if (categoryFilter != null && categoryRepository != null) {
            categoryFilter.setConverter(new StringConverter<>() {
                @Override
                public String toString(Category object) {
                    return object == null ? null : object.getCategoryName();
                }

                @Override
                public Category fromString(String string) {
                    return null;
                }
            });
            FxAsync.onFxSuccess(
                    FxAsync.supply(() -> {
                        List<Category> categories = new java.util.ArrayList<>(
                                ClientCacheService.getCategories(categoryRepository));
                        categories.addFirst(new Category(null, "All Categories"));
                        return categories;
                    }),
                    categories -> {
                        categoryFilter.setItems(FXCollections.observableArrayList(categories));
                        categoryFilter.getSelectionModel().selectFirst();
                    });
        }

        if (yearFilter != null) {
            int currentYear = Year.now().getValue();
            yearFilter.getItems().add(null);
            for (int i = currentYear; i >= 2000; i--) {
                yearFilter.getItems().add(i);
            }
        }

        if (monthFilter != null) {
            monthFilter.getItems().add(null);
            for (java.time.Month month : java.time.Month.values()) {
                String name = month.name();
                monthFilter.getItems().add(name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase());
            }
        }
    }

    /**
     * Sets greeting text and triggers search query refresh.
     */
    private void setupView() {
        if (currentUser == null) return;
        welcomeLabel.setText("Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        refreshMetrics();
    }

    /**
     * Clears all filters, resets pages, and refreshes database listings.
     */
    @FXML
    public void refreshMetrics() {
        if (searchField != null) searchField.clear();
        if (statusFilter != null) statusFilter.setValue(null);
        if (categoryFilter != null) categoryFilter.getSelectionModel().selectFirst();
        if (locationFilter != null) locationFilter.setText(ALL_LOCATIONS);
        if (yearFilter != null) yearFilter.setValue(null);
        if (monthFilter != null) monthFilter.setValue(null);

        onPerformSearchClick();
    }

    private void openLocationPicker() {
        try {
            Popup popup = new Popup();
            popup.setAutoHide(true);

            VBox popupContainer = new VBox(10);
            popupContainer.setPadding(new Insets(12));
            popupContainer.setStyle(
                    "-fx-background-color: #FFFFFF;" +
                            "-fx-background-radius: 8px;" +
                            "-fx-border-color: #E2E8F0;" +
                            "-fx-border-radius: 8px;" +
                            "-fx-border-width: 1px;" +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 12, 0, 0, 4);");

            Label hintLabel = new Label("Select Location");
            hintLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1E293B;");
            popupContainer.getChildren().add(hintLabel);

            Button allLocationsButton = new Button(ALL_LOCATIONS);
            allLocationsButton.setMaxWidth(Double.MAX_VALUE);
            allLocationsButton.setOnAction(_ -> {
                applyLocationSelection(ALL_LOCATIONS);
                popup.hide();
            });
            popupContainer.getChildren().add(allLocationsButton);

            String imagePath = "/org/example/lfrs_group_4_oop/images/image_f887a4.png";
            java.net.URL imageUrl = getClass().getResource(imagePath);
            if (imageUrl == null) {
                LOGGER.warning("Dashboard location picker map asset not found: " + imagePath);
                return;
            }

            ImageView mapImage = new ImageView(new Image(imageUrl.toExternalForm()));
            mapImage.setFitWidth(380);
            mapImage.setPreserveRatio(true);

            Pane mapPane = new Pane(mapImage);
            addLocationZone(mapPane, popup, 15, 15, 115, 310, MapZone.BUILDING, true);
            addLocationZone(mapPane, popup, 150, 15, 90, 180, MapZone.KUBOS_LEON_ARCILLAS, false);
            addLocationZone(mapPane, popup, 245, 15, 120, 140, MapZone.PARKING_GATE, false);
            addLocationZone(mapPane, popup, 150, 200, 90, 125, MapZone.NEAR_COURT, false);
            addLocationZone(mapPane, popup, 245, 200, 120, 125, MapZone.COURT, false);
            addLocationZone(mapPane, popup, 35, 335, 200, 35, MapZone.CANTEEN, false);
            popupContainer.getChildren().add(mapPane);

            popup.getContent().add(popupContainer);
            javafx.geometry.Bounds bounds = locationFilter.localToScreen(locationFilter.getBoundsInLocal());
            if (bounds != null) {
                popup.show(locationFilter, bounds.getMinX(), bounds.getMaxY() + 4);
            }
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.WARNING, "Could not open dashboard location picker", e);
        }
    }

    private void addLocationZone(Pane container, Popup popup, double x, double y, double width, double height, MapZone zone, boolean needsFloor) {
        Rectangle overlay = new Rectangle(x, y, width, height);
        overlay.setStyle("-fx-fill: rgba(255, 255, 255, 0.01); -fx-cursor: hand;");
        overlay.setOnMouseEntered(_ -> overlay.setStyle("-fx-fill: rgba(194, 39, 39, 0.15); -fx-stroke: #C22727; -fx-stroke-width: 1.5px; -fx-cursor: hand;"));
        overlay.setOnMouseExited(_ -> overlay.setStyle("-fx-fill: rgba(255, 255, 255, 0.01); -fx-stroke: transparent; -fx-cursor: hand;"));
        overlay.setOnMouseClicked(_ -> {
            if (needsFloor) {
                List<String> floors = List.of("All Floors", "1st Floor", "2nd Floor", "3rd Floor", "4th Floor");
                ChoiceDialog<String> floorDialog = new ChoiceDialog<>("All Floors", floors);
                floorDialog.setTitle("Floor Selection");
                floorDialog.setHeaderText(zone.getDisplayName());
                floorDialog.setContentText("Select level:");
                floorDialog.showAndWait().ifPresent(selectedFloor -> {
                    String location = "All Floors".equals(selectedFloor)
                            ? zone.getDisplayName()
                            : zone.getDisplayName() + " - " + selectedFloor;
                    applyLocationSelection(location);
                    popup.hide();
                });
                return;
            }
            applyLocationSelection(zone.getDisplayName());
            popup.hide();
        });
        container.getChildren().add(overlay);
    }

    private void applyLocationSelection(String location) {
        if (locationFilter != null) {
            locationFilter.setText(location == null || location.isBlank() ? ALL_LOCATIONS : location);
        }
        onPerformSearchClick();
    }

    /**
     * Overwrites Overview cards counts with updated metric integers.
     *
     * @param metrics Container class displaying overview totals.
     */
    private void updateOverviewUI(org.example.lfrs_group_4_oop.dto.DashboardMetrics metrics) {
        if (totalReportsLabel != null) totalReportsLabel.setText(String.valueOf(metrics.total()));
        if (lostItemsLabel != null) lostItemsLabel.setText(String.valueOf(metrics.lost()));
        if (foundItemsLabel != null) foundItemsLabel.setText(String.valueOf(metrics.found()));
        if (claimedLabel != null) claimedLabel.setText(String.valueOf(metrics.claimed()));
        if (unclaimedLabel != null) unclaimedLabel.setText(String.valueOf(metrics.unclaimed()));
    }

    /**
     * FXML handler that toggles the collapsible filter panel visibility.
     */
    @FXML
    public void toggleFilterPanel() {
        if (filterPanel != null) {
            boolean isVisible = filterPanel.isVisible();
            filterPanel.setVisible(!isVisible);
            filterPanel.setManaged(!isVisible);
        }
    }

    /**
     * FXML handler that performs active search using keyword inputs and Combo-Box filters.
     */
    @FXML
    public void onPerformSearchClick() {
        loadDashboardPage(1);
    }

    @FXML
    private void onGalleryClick(javafx.event.ActionEvent event) {
        SceneManager.showGallery(currentUser);
    }
    @FXML
    private void onMapClick(javafx.event.ActionEvent event) {
        SceneManager.showMap(currentUser);
    }
    @FXML
    public void onToggleChatClick() {
        if (chatPanel == null) {
            return;
        }
        chatPanelOpen = !chatPanelOpen;
        if (chatPanelOpen) {
            seedChatIfNeeded();
            chatPanel.setManaged(true);
            chatPanel.setVisible(true);
            animateChatPanel(true);
        } else {
            animateChatPanel(false);
        }
    }

    @FXML
    public void onSendChatClick() {
        if (chatInputField == null || chatInputField.getText() == null || chatInputField.getText().isBlank() || chatWaiting) {
            return;
        }
        sendChatMessage(chatInputField.getText().trim());
        chatInputField.clear();
    }

    @FXML
    public void onChatSuggestionAvailabilityClick() {
        sendChatMessage("Show available Found items that may be claimed.");
    }

    @FXML
    public void onChatSuggestionClaimClick() {
        sendChatMessage("How do I claim a Found item in the PUP LFRS?");
    }

    private void sendChatMessage(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        seedChatIfNeeded();
        appendChatMessage(message, true);
        HBox thinkingRow = appendChatMessage("Thinking...", false);
        setChatWaiting(true);
        FxAsync.supply(() -> aiChatClient.apply(message))
                .whenComplete((response, throwable) -> FxAsync.runOnFxThread(() -> {
                    setChatWaiting(false);
                    removeChatMessage(thinkingRow);
                    if (throwable != null || response == null || response.isBlank()) {
                        LOGGER.log(java.util.logging.Level.WARNING, "AI chat failed", throwable);
                        appendChatMessage(resolveChatFailureResponse(message), false);
                        return;
                    }
                    appendChatMessage(response, false);
                }));
    }

    private String resolveChatFailureResponse(String message) {
        if (ConnectionModeService.isOnlineMode() && localAiChatService != null) {
            try {
                String fallbackResponse = localAiChatService.chat(message);
                if (fallbackResponse != null && !fallbackResponse.isBlank()) {
                    return "Online assistant timed out. Showing local records instead:\n\n" + fallbackResponse;
                }
            } catch (Exception e) {
                LOGGER.log(java.util.logging.Level.WARNING, "Local AI chat fallback failed", e);
            }
        }
        return formatChatFailure();
    }

    private String formatChatFailure() {
        if (ConnectionModeService.isOnlineMode()) {
            return "The Gemini assistant is unavailable right now. Switch to Offline mode to use local records.";
        }
        return "The local assistant could not respond. Check that local records and local LLM files are available.";
    }

    private void seedChatIfNeeded() {
        if (chatSeeded || chatMessages == null) {
            return;
        }
        chatSeeded = true;
        if (ConnectionModeService.isOfflineMode()) {
            appendChatMessage("Offline assistant is using local records from this device.", false);
        } else {
            appendChatMessage("Ask me about available found items or claim steps.", false);
        }
    }

    private HBox appendChatMessage(String text, boolean userMessage) {
        if (chatMessages == null) {
            return null;
        }
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(CHAT_BUBBLE_MAX_WIDTH);
        bubble.setPrefWidth(CHAT_BUBBLE_MAX_WIDTH);
        bubble.setMinHeight(Region.USE_PREF_SIZE);
        bubble.getStyleClass().add(userMessage ? "chat-message-user" : "chat-message-ai");
        HBox row = new HBox(bubble);
        row.setMaxWidth(Double.MAX_VALUE);
        row.setAlignment(userMessage ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        chatMessages.getChildren().add(row);
        scrollChatToBottom();
        return row;
    }

    private void removeChatMessage(HBox row) {
        if (chatMessages != null && row != null) {
            chatMessages.getChildren().remove(row);
            scrollChatToBottom();
        }
    }

    private void scrollChatToBottom() {
        if (chatScrollPane != null) {
            FxAsync.runOnFxThread(() -> chatScrollPane.setVvalue(1.0));
        }
    }

    private void setChatWaiting(boolean waiting) {
        chatWaiting = waiting;
        if (chatSendButton != null) {
            chatSendButton.setDisable(waiting);
            chatSendButton.setText(waiting ? "..." : "Send");
        }
        if (chatInputField != null) {
            chatInputField.setDisable(waiting);
        }
    }

    private void animateChatPanel(boolean opening) {
        if (chatPanel == null) {
            return;
        }
        FadeTransition fade = new FadeTransition(Duration.millis(160), chatPanel);
        fade.setFromValue(opening ? 0 : 1);
        fade.setToValue(opening ? 1 : 0);
        TranslateTransition slide = new TranslateTransition(Duration.millis(160), chatPanel);
        slide.setFromY(opening ? 16 : 0);
        slide.setToY(opening ? 0 : 16);
        if (!opening) {
            fade.setOnFinished(_ -> {
                chatPanel.setVisible(false);
                chatPanel.setManaged(false);
            });
        }
        slide.play();
        fade.play();
    }

    /**
     * Updates Trend indicator styling and value labels.
     *
     * @param trends The trends metrics object.
     */
    private void updateTrendUI(TrendMetrics trends) {
        applyTrend(totalTrendLabel, trends.totalTrend());
        applyTrend(lostTrendLabel, trends.lostTrend());
        applyTrend(foundTrendLabel, trends.foundTrend());
        applyTrend(claimedTrendLabel, trends.claimedTrend());
        applyTrend(unclaimedTrendLabel, trends.unclaimedTrend());
    }

    /**
     * Applies styling classes to trends tags (e.g. green for upward founds).
     *
     * @param label The trend display label.
     * @param trend The calculated trends indicator metrics wrapper.
     */
    private void applyTrend(Label label, StatusTrend trend) {
        if (label == null) return;
        label.setText(trend.toDisplayString());
        label.getStyleClass().removeAll("trend-up", "trend-down", "trend-neutral");
        label.getStyleClass().add(trend.getStyleClass());
    }

    /**
     * FXML handler that redirects the user to the active dashboard.
     */
    @FXML
    public void onDashboardClick() {
        SceneManager.showDashboard(currentUser);
    }

    /**
     * FXML handler that redirects the user to My Reports view.
     */
    @FXML
    public void onMyReportsClick() {
        SceneManager.showMyReports();
    }

    /**
     * FXML handler that opens the report creation panel.
     */
    @FXML
    public void onReportClick() {
        try {
            LOGGER.info("Debug: Report button clicked in DashboardController");
            SceneManager.showReport();
        } catch (Exception e) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText("Could not open Report page");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * FXML handler that redirects the session to the login screen.
     */
    @FXML
    protected void onLogoutClick() {
        SceneManager.showLogin();
    }

    /**
     * FXML handler that opens the Profile view.
     */
    @FXML
    public void onProfileClick() {
        SceneManager.showProfile();
    }

    /**
     * Computes the subset page slice based on active pageIndex and populates the TableView.
     * Toggles enabling states of pagination controls (First, Prev, Next, Last).
     */
    private void updatePaginatedTable() {
        if (pageLabel != null) {
            pageLabel.setText(String.format("Page %d of %d", currentPage, totalPages));
        }
        if (totalItemsLabel != null) {
            totalItemsLabel.setText("Total Records: " + totalItems);
        }
        updatePaginationControls(false);
    }

    /**
     * FXML handler that jumps back to the first page in pagination.
     */
    @FXML
    public void onFirstPageClick() {
        if (currentPage > 1) {
            loadDashboardPage(1);
        }
    }

    /**
     * FXML handler that decrements page index by 1.
     */
    @FXML
    public void onPrevPageClick() {
        if (currentPage > 1) {
            loadDashboardPage(currentPage - 1);
        }
    }

    /**
     * FXML handler that increments page index by 1.
     */
    @FXML
    public void onNextPageClick() {
        if (currentPage < totalPages) {
            loadDashboardPage(currentPage + 1);
        }
    }

    /**
     * FXML handler that jumps to the final page in pagination.
     */
    @FXML
    public void onLastPageClick() {
        if (currentPage < totalPages) {
            loadDashboardPage(totalPages);
        }
    }

    @FXML
    public void onLaunchDumbotClick() {
        try {
            // 1. Load the layout asset directly
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/lfrs_group_4_oop/fxml/chatpopup.fxml"));
            javafx.scene.Parent root = loader.load();

            // 2. Extract the controller as a completely generic Object to bypass compilation checks
            Object rawController = loader.getController();

            if (rawController != null) {
                try {
                    // Use reflection to look for and execute setResults if it exists
                    java.lang.reflect.Method setResultsMethod = rawController.getClass().getMethod(
                            "setResults", java.util.List.class, org.example.lfrs_group_4_oop.entity.User.class
                    );
                    // Safe fallback check: passes null user session if your field name varies
                    setResultsMethod.invoke(rawController, null, null);
                } catch (Exception e) {
                    System.out.println("Optional controller session linking bypassed safely.");
                }
            }

            // 3. Open up the Stage window container
            javafx.stage.Stage popupStage = new javafx.stage.Stage();
            popupStage.setTitle("LFRS Dumbot Offline Engine");
            popupStage.initModality(javafx.stage.Modality.NONE);
            popupStage.setResizable(false);
            popupStage.setScene(new javafx.scene.Scene(root));

            // 4. Default fixed location screen layout mapping coordinates
            popupStage.setX(150.0);
            popupStage.setY(150.0);

            popupStage.show();

        } catch (Exception e) {
            System.err.println("Dumbot UI Spawning Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadDashboardPage(int requestedPage) {
        if (itemRepository == null || itemDataAggregator == null || itemTable == null) return;

        DashboardQueryState queryState = buildQueryState(requestedPage);
        activeQueryState = queryState;
        long searchToken = latestSearchToken.incrementAndGet();

        var cachedPage = ClientCacheService.getDashboardPage(queryState);
        var cachedMetrics = ClientCacheService.getDashboardMetrics(queryState);
        var cachedTrends = ClientCacheService.getDashboardTrends(queryState);

        if (cachedPage.isPresent() && cachedMetrics.isPresent() && cachedTrends.isPresent()) {
            // Synchronous Fast-Path: Immediately render fully cached view to avoid a loading flash
            DashboardPageResult pageResult = new DashboardPageResult(cachedPage.get().items());
            DashboardMetrics metrics = cachedMetrics.get();
            TrendMetrics trends = cachedTrends.get();

            applyDashboardResult(queryState, new DashboardLoadResult(new DashboardPageWithMetrics(pageResult, metrics), trends));
            setLoadingState(false);

            // Silently refresh in the background to update the cache and update UI if any changed
            triggerSilentBackgroundRefresh(queryState, searchToken);
            return;
        }

        // Standard Async Path: Show loading state since some data is not cached
        setLoadingState(true);

        CompletableFuture<DashboardPageResult> pageFuture = cachedPage
                .map(entry -> CompletableFuture.completedFuture(new DashboardPageResult(entry.items())))
                .orElseGet(() -> createPageFuture(queryState));
        CompletableFuture<DashboardMetrics> metricsFuture = createMetricsFuture(queryState);
        CompletableFuture<TrendMetrics> trendFuture = createTrendsFuture(queryState);

        pageFuture.thenCombine(metricsFuture, DashboardPageWithMetrics::new)
                .thenCombine(trendFuture, DashboardLoadResult::new)
                .whenComplete((result, throwable) -> FxAsync.runOnFxThread(() -> {
                    if (searchToken != latestSearchToken.get()) {
                        return;
                    }
                    setLoadingState(false);
                    if (throwable != null) {
                        LOGGER.log(java.util.logging.Level.SEVERE, "Error loading dashboard page", throwable);
                        return;
                    }
                    applyDashboardResult(queryState, result);
                }));
    }

    private void triggerSilentBackgroundRefresh(DashboardQueryState queryState, long searchToken) {
        CompletableFuture<DashboardPageResult> pageFuture = createPageFuture(queryState);
        CompletableFuture<DashboardMetrics> metricsFuture = FxAsync.supply(() -> {
            DashboardMetrics metrics = itemRepository.countMetricsWithFilters(queryState.toCriteria());
            ClientCacheService.putDashboardMetrics(queryState, metrics);
            return metrics;
        });
        CompletableFuture<TrendMetrics> trendFuture = FxAsync.supply(() -> {
            TrendMetrics trends = loadTrends(queryState.reporterId());
            if (trends != null) {
                ClientCacheService.putDashboardTrends(queryState, trends);
            }
            return trends;
        });

        pageFuture.thenCombine(metricsFuture, DashboardPageWithMetrics::new)
                .thenCombine(trendFuture, DashboardLoadResult::new)
                .whenComplete((result, throwable) -> FxAsync.runOnFxThread(() -> {
                    if (searchToken != latestSearchToken.get()) {
                        return;
                    }
                    if (throwable != null) {
                        LOGGER.log(java.util.logging.Level.WARNING, "Error during dashboard silent background refresh", throwable);
                        return;
                    }
                    applyDashboardResult(queryState, result);
                }));
    }

    private CompletableFuture<DashboardPageResult> createPageFuture(DashboardQueryState queryState) {
        CompletableFuture<List<Item>> itemsFuture = FxAsync.supply(
                () -> itemRepository.searchWithFilters(queryState.toCriteria(), queryState.page(), queryState.size()));

        return itemsFuture
                .thenApply(items -> {
                    List<ItemDisplayDto> dtos = aggregatePageItems(items);
                    ClientCacheService.putDashboardPage(queryState, dtos);
                    return new DashboardPageResult(dtos);
                });
    }

    private CompletableFuture<DashboardMetrics> createMetricsFuture(DashboardQueryState queryState) {
        return ClientCacheService.getDashboardMetrics(queryState)
                .map(CompletableFuture::completedFuture)
                .orElseGet(() -> FxAsync.supply(() -> {
                    DashboardMetrics metrics = itemRepository.countMetricsWithFilters(queryState.toCriteria());
                    ClientCacheService.putDashboardMetrics(queryState, metrics);
                    return metrics;
                }));
    }

    private CompletableFuture<TrendMetrics> createTrendsFuture(DashboardQueryState queryState) {
        return ClientCacheService.getDashboardTrends(queryState)
                .map(CompletableFuture::completedFuture)
                .orElseGet(() -> FxAsync.supply(() -> {
                    TrendMetrics trends = loadTrends(queryState.reporterId());
                    if (trends != null) {
                        ClientCacheService.putDashboardTrends(queryState, trends);
                    }
                    return trends;
                }));
    }

    private DashboardQueryState buildQueryState(int requestedPage) {
        String keyword = searchField == null ? null : searchField.getText();
        String selectedStatus = statusFilter == null ? null : statusFilter.getValue();

        Integer categoryId = null;
        if (categoryFilter != null && categoryFilter.getValue() != null && categoryFilter.getValue().getId() != null) {
            categoryId = categoryFilter.getValue().getId();
        }

        Integer year = yearFilter != null ? yearFilter.getValue() : null;
        Integer month = null;
        if (monthFilter != null && monthFilter.getValue() != null) {
            month = java.time.Month.valueOf(monthFilter.getValue().toUpperCase()).getValue();
        }
        Integer reporterId = isMyReportsView && currentUser != null ? currentUser.getId() : null;
        String selectedLocation = locationFilter == null ? null : locationFilter.getText();

        return new DashboardQueryState(
                keyword,
                selectedStatus,
                categoryId,
                year,
                month,
                reporterId,
                selectedLocation,
                Math.max(1, requestedPage),
                Math.max(1, pageSize));
    }

    private List<ItemDisplayDto> aggregatePageItems(List<Item> items) {
        if (items == null || items.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        if (categoryRepository == null) {
            return itemDataAggregator.aggregateList(items);
        }
        Map<Integer, String> categoryMap = ClientCacheService.getCategories(categoryRepository).stream()
                .collect(Collectors.toMap(Category::getId, Category::getCategoryName));
        return items.stream()
                .map(item -> new ItemDisplayDto.Builder()
                        .id(item.getId())
                        .title(item.getTitle())
                        .description(item.getDescription())
                        .imagePath(item.getImagePath())
                        .categoryName(categoryMap.getOrDefault(item.getCategoryId(), "Uncategorized"))
                        .status(item.getStatus())
                        .location(item.getLocation())
                        .rawDate(item.getDateReported())
                        .reporterName(item.getReporterName())
                        .build())
                .toList();
    }

    private TrendMetrics loadTrends(Integer reporterId) {
        if (reportService == null) {
            return null;
        }
        try {
            return reportService.calculateTrends(reporterId);
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.WARNING, "Could not load trend data", e);
            return null;
        }
    }

    private void applyDashboardResult(DashboardQueryState queryState, DashboardLoadResult result) {
        DashboardPageResult pageResult = result.pageWithMetrics().pageResult();
        DashboardMetrics metrics = result.pageWithMetrics().metrics();
        currentPage = queryState.page();
        pageSize = queryState.size();
        totalItems = metrics.total();
        totalPages = totalItems == 0 ? 1 : (int) Math.ceil((double) totalItems / queryState.size());
        itemTable.setItems(FXCollections.observableArrayList(pageResult.items()));
        updateOverviewUI(metrics);
        updatePaginatedTable();
        if (result.trends() != null) {
            updateTrendUI(result.trends());
        }
    }

    private void setLoadingState(boolean loading) {
        if (searchButton != null) {
            searchButton.setDisable(loading);
            searchButton.setText(loading ? "Loading..." : "Search");
        }
        updatePaginationControls(loading);
        if (loading && itemTable != null) {
            itemTable.setPlaceholder(new Label("Loading..."));
        }
    }

    private void updatePaginationControls(boolean loading) {
        boolean onFirstPage = currentPage <= 1;
        boolean onLastPage = currentPage >= totalPages;
        if (firstPageButton != null) firstPageButton.setDisable(loading || onFirstPage);
        if (prevPageButton != null) prevPageButton.setDisable(loading || onFirstPage);
        if (nextPageButton != null) nextPageButton.setDisable(loading || onLastPage);
        if (lastPageButton != null) lastPageButton.setDisable(loading || onLastPage);
        if (pageSizeComboBox != null) pageSizeComboBox.setDisable(loading);
    }

    private record DashboardPageResult(List<ItemDisplayDto> items) {
    }

    private record DashboardPageWithMetrics(DashboardPageResult pageResult, DashboardMetrics metrics) {
    }

    private record DashboardLoadResult(DashboardPageWithMetrics pageWithMetrics, TrendMetrics trends) {
    }
}

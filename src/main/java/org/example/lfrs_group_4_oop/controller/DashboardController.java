package org.example.lfrs_group_4_oop.controller;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.service.ReportService;
import org.example.lfrs_group_4_oop.util.ClientCacheService;
import org.example.lfrs_group_4_oop.util.FxAsync;
import org.example.lfrs_group_4_oop.util.HttpClientUtils;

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
    private Button aiSearchButton;

    @FXML
    private Button chatbotToggleButton;

    @FXML
    private VBox chatPanel;

    @FXML
    private VBox chatMessages;

    @FXML
    private TextField chatInputField;

    @FXML
    private Button chatSendButton;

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

    private Function<String, ItemSearchCriteria> aiSearchClient = HttpClientUtils::postParseSearch;

    private Function<String, String> aiChatClient = HttpClientUtils::postChat;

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
    }

    private void setupAiControls() {
        if (aiSearchButton != null) {
            org.example.lfrs_group_4_oop.util.AnimationUtils.makeTactile(aiSearchButton);
        }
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
                        SceneManager.showItemDetail(rowData);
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

        org.example.lfrs_group_4_oop.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        populateFilters();
        setupView();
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
        if (yearFilter != null) yearFilter.setValue(null);
        if (monthFilter != null) monthFilter.setValue(null);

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
    public void onAiSearchClick() {
        if (searchField == null || searchField.getText() == null || searchField.getText().isBlank()) {
            return;
        }
        String query = searchField.getText().trim();
        setAiSearchLoading(true);
        FxAsync.supply(() -> aiSearchClient.apply(query))
                .whenComplete((criteria, throwable) -> FxAsync.runOnFxThread(() -> {
                    setAiSearchLoading(false);
                    if (throwable != null || criteria == null) {
                        LOGGER.log(java.util.logging.Level.WARNING, "AI search parsing failed", throwable);
                        return;
                    }
                    applyAiSearchCriteria(criteria);
                    loadDashboardPage(1);
                }));
    }

    private void applyAiSearchCriteria(ItemSearchCriteria criteria) {
        if (searchField != null) {
            searchField.setText(criteria.keyword() == null ? "" : criteria.keyword());
        }
        if (statusFilter != null) {
            statusFilter.setValue(criteria.status() == null ? "All" : criteria.status());
        }
        if (categoryFilter != null) {
            selectCategory(criteria.categoryId());
        }
        if (yearFilter != null) {
            yearFilter.setValue(criteria.year());
        }
        if (monthFilter != null) {
            monthFilter.setValue(toMonthName(criteria.month()));
        }
    }

    private void selectCategory(Integer categoryId) {
        if (categoryId == null || categoryFilter.getItems() == null) {
            categoryFilter.getSelectionModel().selectFirst();
            return;
        }
        categoryFilter.getItems().stream()
                .filter(category -> category != null && categoryId.equals(category.getId()))
                .findFirst()
                .ifPresentOrElse(categoryFilter::setValue, () -> categoryFilter.getSelectionModel().selectFirst());
    }

    private String toMonthName(Integer month) {
        if (month == null || month < 1 || month > 12) {
            return null;
        }
        java.time.Month value = java.time.Month.of(month);
        String name = value.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    private void setAiSearchLoading(boolean loading) {
        if (aiSearchButton != null) {
            aiSearchButton.setDisable(loading);
            aiSearchButton.setText(loading ? "Thinking..." : "AI Search");
        }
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
        sendChatMessage("What recently reported items may be available?");
    }

    @FXML
    public void onChatSuggestionClaimClick() {
        sendChatMessage("How do I claim an item in the PUP LFRS?");
    }

    private void sendChatMessage(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        seedChatIfNeeded();
        appendChatMessage(message, true);
        setChatWaiting(true);
        FxAsync.supply(() -> aiChatClient.apply(message))
                .whenComplete((response, throwable) -> FxAsync.runOnFxThread(() -> {
                    setChatWaiting(false);
                    if (throwable != null || response == null || response.isBlank()) {
                        LOGGER.log(java.util.logging.Level.WARNING, "AI chat failed", throwable);
                        appendChatMessage("I could not reach the assistant right now. Please try again later.", false);
                        return;
                    }
                    appendChatMessage(response, false);
                }));
    }

    private void seedChatIfNeeded() {
        if (chatSeeded || chatMessages == null) {
            return;
        }
        chatSeeded = true;
        appendChatMessage("Ask me about recently reported lost and found items or claim steps.", false);
    }

    private void appendChatMessage(String text, boolean userMessage) {
        if (chatMessages == null) {
            return;
        }
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(270);
        bubble.getStyleClass().add(userMessage ? "chat-message-user" : "chat-message-ai");
        HBox row = new HBox(bubble);
        row.setAlignment(userMessage ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        chatMessages.getChildren().add(row);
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

        return new DashboardQueryState(
                keyword,
                selectedStatus,
                categoryId,
                year,
                month,
                reporterId,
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
        if (aiSearchButton != null) {
            aiSearchButton.setDisable(loading);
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

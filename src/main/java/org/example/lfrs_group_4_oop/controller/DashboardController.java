package org.example.lfrs_group_4_oop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.dto.StatusTrend;
import org.example.lfrs_group_4_oop.dto.TrendMetrics;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.service.ReportService;

import java.time.Year;
import java.util.List;
import java.util.logging.Logger;

/**
 * Controller for the main application dashboard.
 * Provides role-based views for Administrators and Standard Users.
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
    private List<ItemDisplayDto> allFilteredDtos = new java.util.ArrayList<>();

    private ReportService reportService;
    private ItemRepository itemRepository;
    private CategoryRepository categoryRepository;
    private ItemDataAggregator itemDataAggregator;
    private User currentUser;
    private boolean isMyReportsView = false;

    /*
    * This code represents the user/admin own report in the lost and found.
    * */
    public void setMyReportsMode(boolean isMyReportsView) {
        this.isMyReportsView = isMyReportsView;
        
        if (welcomeContainer != null) {
            welcomeContainer.setVisible(!isMyReportsView);
            welcomeContainer.setManaged(!isMyReportsView);
        }

        if (isMyReportsView && currentUser != null) {
            // Label is hidden, but keeping text update for state consistency if ever toggled back
            welcomeLabel.setText("My Reports - " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        }
        
        if (reportedByColumn != null) {
            reportedByColumn.setVisible(!isMyReportsView);
        }

        updateNavStyles();
        refreshMetrics();
    }

    private void updateNavStyles() {
        if (navDashboard != null && navMyReports != null) {
            // Clean slate
            navDashboard.getStyleClass().removeAll(STYLE_ACTIVE);
            navMyReports.getStyleClass().removeAll(STYLE_ACTIVE);
            if (navReport != null) navReport.getStyleClass().removeAll(STYLE_ACTIVE);

            // Apply correctly
            if (isMyReportsView) {
                navMyReports.getStyleClass().add(STYLE_ACTIVE);
            } else {
                navDashboard.getStyleClass().add(STYLE_ACTIVE);
            }
        }
    }

    @FXML
    public void initialize() {
        updateNavStyles();
        setupFilters();
        setupTableInteraction();
        configureTableColumns();
    }

    private void setupFilters() {
        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList("All", "Lost", "Found", "Claimed"));
        }
        
        if (pageSizeComboBox != null) {
            pageSizeComboBox.setItems(FXCollections.observableArrayList(10, 25, 50, 100));
            pageSizeComboBox.setValue(10);
            pageSizeComboBox.setOnAction(_ -> {
                pageSize = pageSizeComboBox.getValue();
                totalPages = (int) Math.ceil((double) allFilteredDtos.size() / pageSize);
                if (totalPages == 0) totalPages = 1;
                currentPage = 1;
                updatePaginatedTable();
            });
        }
        
        if (searchButton != null) {
            org.example.lfrs_group_4_oop.util.AnimationUtils.makeTactile(searchButton);
        }
    }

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
     * Injects dependencies and initializes the dashboard.
     * 
     * @param reportService Service for fetching metrics.
     * @param itemRepository Repository for fetching raw items.
     * @param categoryRepository Repository for categories.
     * @param itemDataAggregator Service for converting items to DTOs.
     * @param currentUser The currently logged-in user.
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
        setupView();
        populateFilters();
    }

    private void populateFilters() {
        if (categoryFilter != null && categoryRepository != null) {
            List<Category> categories = categoryRepository.findAll();
            // Add a dummy "All Categories" option
            Category allCategory = new Category(null, "All Categories");
            categories.addFirst(allCategory);
            categoryFilter.setItems(FXCollections.observableArrayList(categories));
            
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
            categoryFilter.getSelectionModel().selectFirst();
        }

        if (yearFilter != null) {
            int currentYear = Year.now().getValue();
            yearFilter.getItems().add(null); // Add "Any Year"
            for (int i = currentYear; i >= 2000; i--) {
                yearFilter.getItems().add(i);
            }
        }

        if (monthFilter != null) {
            monthFilter.getItems().add(null); // Add "Any Month"
            for (java.time.Month month : java.time.Month.values()) {
                String name = month.name();
                monthFilter.getItems().add(name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase());
            }
        }
    }

    private void setupView() {
        if (currentUser == null) return;

        welcomeLabel.setText("Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")");

        refreshMetrics();
    }

    /**
     * Resets filters and updates the dashboard metrics and item table.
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

    private void updateOverviewUI(org.example.lfrs_group_4_oop.dto.DashboardMetrics metrics) {
        if (totalReportsLabel != null) totalReportsLabel.setText(String.valueOf(metrics.total()));
        if (lostItemsLabel != null) lostItemsLabel.setText(String.valueOf(metrics.lost()));
        if (foundItemsLabel != null) foundItemsLabel.setText(String.valueOf(metrics.found()));
        if (claimedLabel != null) claimedLabel.setText(String.valueOf(metrics.claimed()));
        if (unclaimedLabel != null) unclaimedLabel.setText(String.valueOf(metrics.unclaimed()));
    }

    @FXML
    public void toggleFilterPanel() {
        if (filterPanel != null) {
            boolean isVisible = filterPanel.isVisible();
            filterPanel.setVisible(!isVisible);
            filterPanel.setManaged(!isVisible);
        }
    }

    @FXML
    public void onPerformSearchClick() {
        if (itemRepository == null || itemDataAggregator == null || itemTable == null) return;

        String keyword = searchField.getText();
        String selectedStatus = statusFilter != null ? statusFilter.getValue() : null;
        
        Integer categoryId = null;
        if (categoryFilter != null && categoryFilter.getValue() != null && categoryFilter.getValue().getId() != null) {
            categoryId = categoryFilter.getValue().getId();
        }

        Integer year = yearFilter != null ? yearFilter.getValue() : null;
        Integer month = null;
        if (monthFilter != null && monthFilter.getValue() != null) {
            month = java.time.Month.valueOf(monthFilter.getValue().toUpperCase()).getValue();
        }

        try {
            Integer reporterId = isMyReportsView ? currentUser.getId() : null;
            List<Item> items = itemRepository.searchWithFilters(keyword, selectedStatus, categoryId, year, month, reporterId);
            
            if (reportService != null) {
                org.example.lfrs_group_4_oop.dto.DashboardMetrics metrics = reportService.calculateMetrics(items);
                updateOverviewUI(metrics);
            }

            List<ItemDisplayDto> dtos = itemDataAggregator.aggregateList(items);
            allFilteredDtos = dtos;
            totalPages = (int) Math.ceil((double) allFilteredDtos.size() / pageSize);
            if (totalPages == 0) totalPages = 1;
            currentPage = 1;
            updatePaginatedTable();

            loadTrends();
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.SEVERE, "Error performing search", e);
        }
    }

    private void loadTrends() {
        if (reportService == null) return;
        try {
            Integer reporterId = isMyReportsView ? currentUser.getId() : null;
            TrendMetrics trends = reportService.calculateTrends(reporterId);
            updateTrendUI(trends);
        } catch (Exception e) {
            LOGGER.log(java.util.logging.Level.WARNING, "Could not load trend data", e);
        }
    }

    private void updateTrendUI(TrendMetrics trends) {
        applyTrend(totalTrendLabel, trends.totalTrend());
        applyTrend(lostTrendLabel, trends.lostTrend());
        applyTrend(foundTrendLabel, trends.foundTrend());
        applyTrend(claimedTrendLabel, trends.claimedTrend());
        applyTrend(unclaimedTrendLabel, trends.unclaimedTrend());
    }

    private void applyTrend(Label label, StatusTrend trend) {
        if (label == null) return;
        label.setText(trend.toDisplayString());
        label.getStyleClass().removeAll("trend-up", "trend-down", "trend-neutral");
        label.getStyleClass().add(trend.getStyleClass());
    }

    @FXML
    public void onDashboardClick() {
        SceneManager.showDashboard(currentUser);
    }

    @FXML
    public void onMyReportsClick() {
        SceneManager.showMyReports();
    }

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

    @FXML
    protected void onLogoutClick() {
        SceneManager.showLogin();
    }

    @FXML
    public void onProfileClick() {
        SceneManager.showProfile();
    }

    private void updatePaginatedTable() {
        int fromIndex = (currentPage - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, allFilteredDtos.size());
        
        List<ItemDisplayDto> pageItems;
        if (fromIndex < allFilteredDtos.size()) {
            pageItems = allFilteredDtos.subList(fromIndex, toIndex);
        } else {
            pageItems = java.util.Collections.emptyList();
        }
        
        itemTable.setItems(FXCollections.observableArrayList(pageItems));
        
        if (pageLabel != null) {
            pageLabel.setText(String.format("Page %d of %d", currentPage, totalPages));
        }
        if (totalItemsLabel != null) {
            totalItemsLabel.setText("Total Records: " + allFilteredDtos.size());
        }
        
        if (firstPageButton != null) firstPageButton.setDisable(currentPage == 1);
        if (prevPageButton != null) prevPageButton.setDisable(currentPage == 1);
        if (nextPageButton != null) nextPageButton.setDisable(currentPage == totalPages);
        if (lastPageButton != null) lastPageButton.setDisable(currentPage == totalPages);
    }

    @FXML
    public void onFirstPageClick() {
        if (currentPage > 1) {
            currentPage = 1;
            updatePaginatedTable();
        }
    }

    @FXML
    public void onPrevPageClick() {
        if (currentPage > 1) {
            currentPage--;
            updatePaginatedTable();
        }
    }

    @FXML
    public void onNextPageClick() {
        if (currentPage < totalPages) {
            currentPage++;
            updatePaginatedTable();
        }
    }

    @FXML
    public void onLastPageClick() {
        if (currentPage < totalPages) {
            currentPage = totalPages;
            updatePaginatedTable();
        }
    }
}
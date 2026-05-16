package org.example.lfrs_group_4_oop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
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

    @FXML
    private Label welcomeLabel;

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
    private TableView<ItemDisplayDto> itemTable;

    @FXML
    private TableColumn<ItemDisplayDto, String> titleColumn;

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
        if (isMyReportsView && currentUser != null) {
            welcomeLabel.setText("My Reports - " + currentUser.getName() + " (" + currentUser.getRole() + ")");
        }
        refreshMetrics();
    }

    @FXML
    public void initialize() {
        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList("All", "Lost", "Found", "Claimed"));
        }
        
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
        
        setupView();
        populateFilters();
    }

    private void populateFilters() {
        if (categoryFilter != null && categoryRepository != null) {
            List<Category> categories = categoryRepository.findAll();
            // Add a dummy "All Categories" option
            Category allCategory = new Category(null, "All Categories");
            categories.add(0, allCategory);
            categoryFilter.setItems(FXCollections.observableArrayList(categories));
            
            categoryFilter.setConverter(new StringConverter<Category>() {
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
     * Updates the dashboard metrics and item table.
     */
    @FXML
    public void refreshMetrics() {
        if (reportService == null) return;

        Integer reporterId = isMyReportsView && currentUser != null ? currentUser.getId() : null;

        totalReportsLabel.setText(String.valueOf(reportService.getTotalReports(reporterId)));
        lostItemsLabel.setText(String.valueOf(reportService.getLostItemsCount(reporterId)));
        foundItemsLabel.setText(String.valueOf(reportService.getFoundItemsCount(reporterId)));
        claimedLabel.setText(String.valueOf(reportService.getClaimedItemsCount(reporterId)));
        unclaimedLabel.setText(String.valueOf(reportService.getUnclaimedItemsCount(reporterId)));

        if (searchField != null) searchField.clear();
        if (statusFilter != null) statusFilter.setValue(null);
        if (categoryFilter != null) categoryFilter.getSelectionModel().selectFirst();
        if (yearFilter != null) yearFilter.setValue(null);
        if (monthFilter != null) monthFilter.setValue(null);

        loadItemTable();
    }

    /**
     * Fetches all items and populates the TableView.
     */
    private void loadItemTable() {
        if (itemRepository == null || itemDataAggregator == null || itemTable == null) return;

        try {
            List<Item> initialItems = isMyReportsView ? itemRepository.searchWithFilters(null, null, null, null, null, currentUser.getId()) : itemRepository.findAll();
            List<ItemDisplayDto> items = itemDataAggregator.aggregateList(initialItems);
            itemTable.setItems(FXCollections.observableArrayList(items));
        } catch (Exception e) {
            System.err.println("Error loading item table: " + e.getMessage());
        }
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
            List<ItemDisplayDto> dtos = itemDataAggregator.aggregateList(items);
            itemTable.setItems(FXCollections.observableArrayList(dtos));
        } catch (Exception e) {
            System.err.println("Error performing search: " + e.getMessage());
        }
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
    public void onViewItemsClick() {
        refreshMetrics();
    }

    @FXML
    protected void onLogoutClick() {
        SceneManager.showLogin();
    }

    @FXML
    public void onProfileClick() {
        SceneManager.showProfile();
    }
}
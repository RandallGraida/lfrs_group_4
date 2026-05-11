package org.example.lfrs_group_4_oop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.service.ReportService;

import java.util.List;

/**
 * Controller for the main application dashboard.
 * Provides role-based views for Administrators and Standard Users.
 */
public class DashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private VBox adminOverview;

    @FXML
    private VBox standardView;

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
    private TableColumn<ItemDisplayDto, String> locationColumn;

    private ReportService reportService;
    private ItemRepository itemRepository;
    private ItemDataAggregator itemDataAggregator;
    private User currentUser;

    /**
     * Injects dependencies and initializes the dashboard based on the user's role.
     * 
     * @param reportService Service for fetching metrics.
     * @param itemRepository Repository for fetching raw items.
     * @param itemDataAggregator Service for converting items to DTOs.
     * @param currentUser The currently logged-in user.
     */
    public void setDependencies(ReportService reportService, 
                                ItemRepository itemRepository,
                                ItemDataAggregator itemDataAggregator,
                                User currentUser) {
        this.reportService = reportService;
        this.itemRepository = itemRepository;
        this.itemDataAggregator = itemDataAggregator;
        this.currentUser = currentUser;
        
        setupView();
    }

    private void setupView() {
        if (currentUser == null) return;

        welcomeLabel.setText("Welcome, " + currentUser.getName() + " (" + currentUser.getRole() + ")");

        boolean isAdmin = "Administrator".equalsIgnoreCase(currentUser.getRole());
        adminOverview.setVisible(isAdmin);
        adminOverview.setManaged(isAdmin);
        
        standardView.setVisible(!isAdmin);
        standardView.setManaged(!isAdmin);

        if (isAdmin) {
            refreshMetrics();
        }
    }

    /**
     * Updates the admin dashboard metrics and item table.
     */
    @FXML
    public void refreshMetrics() {
        if (reportService == null) return;

        totalReportsLabel.setText(String.valueOf(reportService.getTotalReports()));
        lostItemsLabel.setText(String.valueOf(reportService.getLostItemsCount()));
        foundItemsLabel.setText(String.valueOf(reportService.getFoundItemsCount()));
        claimedLabel.setText(String.valueOf(reportService.getClaimedItemsCount()));
        unclaimedLabel.setText(String.valueOf(reportService.getUnclaimedItemsCount()));

        loadItemTable();
    }

    /**
     * Fetches all items and populates the TableView.
     */
    private void loadItemTable() {
        if (itemRepository == null || itemDataAggregator == null || itemTable == null) return;

        try {
            List<ItemDisplayDto> items = itemDataAggregator.aggregateList(itemRepository.findAll());
            itemTable.setItems(FXCollections.observableArrayList(items));
        } catch (Exception e) {
            System.err.println("Error loading item table: " + e.getMessage());
        }
    }

    @FXML
    public void onDashboardClick() {
        SceneManager.showDashboard(currentUser);
    }

    @FXML
    public void onReportClick() {
        try {
            System.out.println("Debug: Report button clicked in DashboardController");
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
    public void onReportLostClick() {
        // We can pass a flag to showReport if needed, but for now just navigate
        SceneManager.showReport();
    }

    @FXML
    public void onReportFoundClick() {
        SceneManager.showReport();
    }

    @FXML
    public void onViewItemsClick() {
        // For now, view items is on the dashboard for admins
        SceneManager.showDashboard(currentUser);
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

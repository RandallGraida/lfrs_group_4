package org.example.lfrs_group_4_oop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.util.ClientCacheService;
import org.example.lfrs_group_4_oop.util.FxAsync;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Controller responsible for managing the Report Item view.
 * This class handles user interactions for submitting new lost item reports. 
 * It manages form inputs, image selection via a file chooser, populates categories 
 * dynamically from the database, and processes the final submission by persisting 
 * the newly created {@link Item} entity through the {@link ItemModel}.
 */
@org.springframework.web.bind.annotation.RestController
@org.springframework.web.bind.annotation.RequestMapping("/api/reports")
public class ReportController {

    // UI Field Injections
    @FXML
    private ToggleGroup reportTypeGroup;
    @FXML
    private ToggleButton btnLost;
    @FXML
    private ToggleButton btnFound;
    @FXML
    private VBox lostItemForm;
    @FXML
    private VBox lostItemInstruction;
    @FXML
    private VBox foundItemInstruction;

    @FXML
    private TextField titleField;

    @FXML
    private TextArea descriptionField;

    @FXML
    private ComboBox<Category> categoryComboBox;

    @FXML
    private Label imagePathLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Button submitButton;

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
    @SuppressWarnings("unused")
    private StackPane navAvatarContainer;

    @FXML
    private javafx.scene.image.ImageView headerAvatar;

    // Dependencies and State
    private ItemModel itemModel;
    private CategoryRepository categoryRepository;
    private User currentUser;
    private String selectedImagePath;
    private org.example.lfrs_group_4_oop.service.ReportService reportService;
    private Executor backendReadExecutor;

    // No-arg constructor for JavaFX
    public ReportController() {
    }

    // Autowired constructor for Spring Boot dependency injection
    @org.springframework.beans.factory.annotation.Autowired
    public ReportController(
            org.example.lfrs_group_4_oop.service.ReportService reportService,
            @org.springframework.beans.factory.annotation.Qualifier("backendReadExecutor") Executor backendReadExecutor) {
        this.reportService = reportService;
        this.backendReadExecutor = backendReadExecutor;
    }

    @org.springframework.web.bind.annotation.GetMapping("/trends")
    public CompletableFuture<org.springframework.http.ResponseEntity<org.example.lfrs_group_4_oop.dto.TrendMetrics>> getTrends(
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer reporterId) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                org.example.lfrs_group_4_oop.dto.TrendMetrics trends = reportService.calculateTrends(reporterId);
                return org.springframework.http.ResponseEntity.ok(trends);
            } catch (Exception _) {
                return org.springframework.http.ResponseEntity.badRequest().build();
            }
        }, getReadExecutor());
    }

    private Executor getReadExecutor() {
        return backendReadExecutor != null ? backendReadExecutor : CompletableFuture.delayedExecutor(0, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    @FXML
    public void initialize() {
        if (reportTypeGroup != null) {
            reportTypeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
                // If user clicks currently selected toggle, newVal might be null, 
                // so we re-select the old value to prevent unselecting both.
                if (newVal == null) {
                    oldVal.setSelected(true);
                    return;
                }
                applyReportTypeViewState();
            });
        }
        applyReportTypeViewState();
    }

    /**
     * Injects essential dependencies and initializes the form state.
     *
     * @param itemModel          The business logic model for item registration and workflow.
     * @param categoryRepository The repository to fetch available categories for the form.
     * @param currentUser        The currently authenticated user submitting the report.
     */
    public void setDependencies(ItemModel itemModel, CategoryRepository categoryRepository, User currentUser) {
        this.itemModel = itemModel;
        this.categoryRepository = categoryRepository;
        this.currentUser = currentUser;

        org.example.lfrs_group_4_oop.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        initializeForm();
        applyReportTypeViewState();
    }

    private void applyReportTypeViewState() {
        boolean foundSelected = btnFound != null && btnFound.isSelected();
        boolean adminLostSelected = !foundSelected && isAdminUser();

        setNodeVisible(lostItemForm, adminLostSelected);
        setNodeVisible(lostItemInstruction, !foundSelected && !adminLostSelected);
        setNodeVisible(foundItemInstruction, foundSelected);
    }

    private boolean isAdminUser() {
        return currentUser != null && UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole());
    }

    private void setNodeVisible(Node node, boolean visible) {
        if (node == null) {
            return;
        }
        node.setVisible(visible);
        node.setManaged(visible);
    }

    /**
     * Prepares the category combo box.
     * Configures the {@link javafx.util.StringConverter} to display the category name,
     * fetches the list of available categories from the database, and pre-selects the first option.
     */
    private void initializeForm() {
        categoryComboBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.getCategoryName();
            }

            @Override
            public Category fromString(String string) {
                return null; // Not needed for a non-editable ComboBox
            }
        });

        categoryComboBox.setDisable(true);
        FxAsync.onFxSuccess(
                FxAsync.supply(() -> ClientCacheService.getCategories(categoryRepository)),
                this::applyCategories);
    }

    private void applyCategories(List<Category> categories) {
        categoryComboBox.setDisable(false);
        categoryComboBox.setItems(FXCollections.observableArrayList(categories));
        if (!categories.isEmpty()) {
            categoryComboBox.setValue(categories.getFirst());
        }
    }

    /**
     * Handles the "Upload Photo" button click event.
     * Opens a {@link FileChooser} dialog restricted to image files (PNG, JPG, GIF).
     * If a file is selected, its absolute path is stored in state and its name is displayed in the UI.
     */
    @FXML
    public void onSelectImageClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Item Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            selectedImagePath = selectedFile.getAbsolutePath();
            imagePathLabel.setText(selectedFile.getName());
        }
    }

    /**
     * Handles the "Submit" button click event.
     * Constructs a new {@link Item} entity from the form inputs, hardcodes the status to "Lost",
     * attaches the currently logged-in user as the reporter, and registers the item via the model.
     * On success, clears the form and displays a success message. On failure, catches the exception
     * and displays an error message.
     */
    @FXML
    public void onSubmitClick() {
        // Guard against submission when in "Found" state (though the button is hidden, it's good practice)
        if ((btnFound != null && btnFound.isSelected()) || !isAdminUser()) {
            return;
        }

        Item item = buildItemFromForm();
        setSubmitLoading(true);
        FxAsync.supply(() -> {
                    itemModel.registerItem(item);
                    return item;
                })
                .whenComplete((_, throwable) -> FxAsync.runOnFxThread(() -> {
                    setSubmitLoading(false);
                    if (throwable != null) {
                        System.err.println("Report submission failed:");
                        throwable.printStackTrace();
                        statusLabel.setText("Error: " + throwable.getMessage());
                        statusLabel.setStyle("-fx-text-fill: red;");
                        return;
                    }
                    ClientCacheService.invalidateDashboardPages();
                    statusLabel.setText("Item reported successfully!");
                    statusLabel.setStyle("-fx-text-fill: green;");
                    clearForm();
                }));
    }

    private Item buildItemFromForm() {
        Item item = new Item();
        item.setTitle(titleField.getText());
        item.setDescription(descriptionField.getText());
        item.setStatus(ItemModel.STATUS_LOST);
        item.setImagePath(selectedImagePath);
        item.setDateReported(LocalDateTime.now());

        Category selectedCategory = categoryComboBox.getValue();
        if (selectedCategory != null) {
            item.setCategoryId(selectedCategory.getId());
        }

        if (currentUser != null) {
            item.setReporterId(currentUser.getId());
        }
        return item;
    }

    private void clearForm() {
        titleField.clear();
        descriptionField.clear();
        selectedImagePath = null;
        imagePathLabel.setText("No file selected");
    }

    private void setSubmitLoading(boolean loading) {
        if (submitButton != null) {
            submitButton.setDisable(loading);
            submitButton.setText(loading ? "Saving..." : "Submit Report");
        }
    }

    /**
     * Navigates the user to the main Dashboard view.
     */
    @FXML
    public void onDashboardClick() {
        SceneManager.showDashboard(currentUser);
    }

    /**
     * Navigates the user to their specific "My Reports" view.
     */
    @FXML
    public void onMyReportsClick() {
        SceneManager.showMyReports();
    }

    /**
     * Empty handler for the Report navigation button, as the user is already on the Report page.
     */
    @FXML
    public void onReportClick() {
        // Already on report page, do nothing or refresh
    }

    /**
     * Navigates the user to the Profile management view.
     */
    @FXML
    public void onProfileClick() {
        SceneManager.showProfile();
    }
}

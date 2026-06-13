package org.example.lfrs_group_4_oop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.util.ClientCacheService;
import org.example.lfrs_group_4_oop.util.FxAsync;

/**
 * Controller responsible for managing the Item Detail view.
 * This class handles the display of an individual item's information, including its image.
 * It provides role-based functionality, revealing status update controls exclusively to
 * administrative users. Additionally, it dynamically surfaces contextual instructions
 * ("How to claim" vs. "If found instructions") based on the item's current status.
 */
public class ItemDetailController {

    // UI Field Injections
    @FXML
    private Label titleLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private ImageView imageView;

    @FXML
    private StackPane imageContainer;

    // Admin UI Injections
    @FXML
    private VBox adminStatusBox;

    @FXML
    private ComboBox<String> adminStatusComboBox;

    // Dynamic Instruction UI Injections
    @FXML
    private VBox instructionBox;

    @FXML
    private Label instructionTitle;

    @FXML
    private Label instructionBody;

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
    private ImageView headerAvatar;

    // Dependencies and State
    private ItemRepository itemRepository;
    private User currentUser;
    private ItemDisplayDto currentItem;

    @FXML
    private javafx.scene.control.Button updateStatusButton;

    private static final String STATUS_FOUND = "Found";
    private static final String STATUS_LOST = "Lost";

    /**
     * Injects essential dependencies required for the controller's operation.
     *
     * @param itemRepository The repository interface used for data access operations, such as status updates.
     * @param currentUser    The currently authenticated user, used for role-based access control.
     */
    public void setDependencies(ItemRepository itemRepository, User currentUser) {
        this.itemRepository = itemRepository;
        this.currentUser = currentUser;

        org.example.lfrs_group_4_oop.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);

        if (updateStatusButton != null) {
            org.example.lfrs_group_4_oop.util.AnimationUtils.makeTactile(updateStatusButton);
        }
    }

    /**
     * Initializes the view with the specific details of the selected item.
     *
     * @param item The {@link ItemDisplayDto} containing the presentation-ready data of the item.
     */
    public void setItem(ItemDisplayDto item) {
        this.currentItem = item;
        if (item != null) {
            populateBasicDetails(item);
            handleImageRendering(item);
            enforceRoleBasedVisibility(item);
            updateContextualInstructions(item.getStatus());
        }
    }

    private void populateBasicDetails(ItemDisplayDto item) {
        titleLabel.setText(item.getTitle());
        descriptionLabel.setText(item.getDescription());
        categoryLabel.setText(item.getCategoryName());
        locationLabel.setText(item.getLocation());
        statusLabel.setText(item.getStatus());
        applyStatusStyle(item.getStatus());
        dateLabel.setText(item.getDisplayDate());
    }

    /**
     * Applies a semantic CSS style class to the status badge based on the item's current status.
     * Removes any previously applied status class before adding the new one to prevent class accumulation.
     *
     * @param status The status string (e.g. "Lost", "Found", "Claimed")
     */
    private void applyStatusStyle(String status) {
        if (statusLabel == null) return;
        statusLabel.getStyleClass().removeIf(s -> s.startsWith("status-"));
        String cls = switch (status == null ? "" : status.toLowerCase()) {
            case "lost"     -> "status-lost";
            case "found"    -> "status-found";
            case "claimed"  -> "status-claimed";
            default         -> "status-unclaimed";
        };
        statusLabel.getStyleClass().add(cls);
    }

    // --- ABSORBED FROM GITHUB (Uses clean shared ImageUtils helper) ---
    private void handleImageRendering(ItemDisplayDto item) {
        if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
            Image image = org.example.lfrs_group_4_oop.util.ImageUtils.loadFileImage(item.getImagePath());
            if (image != null) {
                imageView.setImage(image);
                imageContainer.setVisible(true);
                imageContainer.setManaged(true);
                return;
            }
        }
        imageContainer.setVisible(false);
        imageContainer.setManaged(false);
    }

    private void enforceRoleBasedVisibility(ItemDisplayDto item) {
        if (currentUser != null && UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole())) {
            adminStatusBox.setVisible(true);
            adminStatusBox.setManaged(true);
            adminStatusComboBox.setItems(FXCollections.observableArrayList(STATUS_LOST, STATUS_FOUND, "Claimed"));
            adminStatusComboBox.setValue(item.getStatus());
        } else {
            adminStatusBox.setVisible(false);
            adminStatusBox.setManaged(false);
        }
    }

    private void updateContextualInstructions(String status) {
        if (STATUS_LOST.equalsIgnoreCase(status)) {
            instructionTitle.setText("If found instructions:");
            instructionBody.setText("If you have found this item, please submit a 'Found' report in the system and mention this item's title. Alternatively, turn it in to the administration office.");
            instructionBox.setVisible(true);
            instructionBox.setManaged(true);
        } else if (STATUS_FOUND.equalsIgnoreCase(status)) {
            instructionTitle.setText("How to claim?");
            instructionBody.setText("To claim this item, please visit the administration office with your student ID and proof of ownership.");
            instructionBox.setVisible(true);
            instructionBox.setManaged(true);
        } else {
            instructionBox.setVisible(false);
            instructionBox.setManaged(false);
        }
    }

    // ==========================================
    //       COMBINED NAVIGATION HANDLERS
    // ==========================================

    @FXML
    public void onBackClick() {
        SceneManager.showDashboard(currentUser);
    }

    // --- FROM YOU (Kept custom navigation targets) ---
    @FXML
    public void onGalleryClick() {
        SceneManager.showGallery(currentUser);
    }

    @FXML
    public void onProfileClick() {
        SceneManager.showProfile();
    }

    // --- FROM YOU ---
    @FXML
    public void onMapClick() {
        SceneManager.showMap(currentUser);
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
        SceneManager.showReport();
    }

    @FXML
    public void onLogoutClick() {
        SceneManager.showLogin();
    }

    // ==========================================
    //    ABSORBED ASYNC MULTI-THREADING (GitHub)
    // ==========================================
    @FXML
    public void onUpdateStatusClick() {
        if (adminStatusComboBox.getValue() != null && currentItem != null && itemRepository != null) {
            String newStatus = adminStatusComboBox.getValue();
            setStatusUpdateLoading(true);

            // Runs the database save operations on a separate background thread
            FxAsync.supply(() -> {
                        itemRepository.updateStatus(currentItem.getId(), newStatus);
                        return newStatus;
                    })
                    // Once the DB finishes, smoothly update the desktop interface elements
                    .whenComplete((updatedStatus, throwable) -> FxAsync.runOnFxThread(() -> {
                        setStatusUpdateLoading(false);
                        if (throwable != null) {
                            statusLabel.setText("Update failed");
                            return;
                        }
                        ClientCacheService.invalidateDashboardPages();
                        statusLabel.setText(updatedStatus);
                        applyStatusStyle(updatedStatus);
                        updateContextualInstructions(updatedStatus);
                    }));
        }
    }

    private void setStatusUpdateLoading(boolean loading) {
        if (updateStatusButton != null) {
            updateStatusButton.setDisable(loading);
            updateStatusButton.setText(loading ? "Updating..." : "Update Status");
        }
        if (adminStatusComboBox != null) {
            adminStatusComboBox.setDisable(loading);
        }
    }
}
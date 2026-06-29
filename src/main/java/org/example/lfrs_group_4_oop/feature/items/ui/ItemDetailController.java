package org.example.lfrs_group_4_oop.feature.items.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.domain.MapZone;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.support.CategoryCacheService;
import org.example.lfrs_group_4_oop.feature.reporting.api.support.DashboardCacheService;
import org.example.lfrs_group_4_oop.feature.shared.ui.cache.ImageCacheService;
import org.example.lfrs_group_4_oop.feature.shared.api.util.FxAsync;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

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
    private TextField adminTitleField;

    @FXML
    private TextArea adminDescriptionArea;

    @FXML
    private ComboBox<Category> adminCategoryComboBox;

    @FXML
    private ComboBox<MapZone> adminLocationComboBox;

    @FXML
    private ComboBox<String> adminStatusComboBox;
    @FXML private ComboBox<String> adminHighValueComboBox;

    @FXML
    private ImageView adminImagePreview;

    @FXML
    private Label adminImagePathLabel;

    @FXML
    private Label adminSaveStatusLabel;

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
    private Button navArchived;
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
    private CategoryRepository categoryRepository;
    private User currentUser;
    private ItemDisplayDto currentItem;
    private Item editableItem;
    private String selectedImagePath;
    private List<Category> loadedCategories = List.of();
    private boolean archiveMode;

    @FXML
    private javafx.scene.control.Button updateStatusButton;

    private static final String STATUS_FOUND = "Found";
    private static final String STATUS_LOST = "Lost";
    private static final String STYLE_ACTIVE = "active";

    /**
     * Injects essential dependencies required for the controller's operation.
     *
     * @param itemRepository The repository interface used for data access operations, such as status updates.
     * @param currentUser    The currently authenticated user, used for role-based access control.
     */
    public void setDependencies(ItemRepository itemRepository, User currentUser) {
        setDependencies(itemRepository, null, currentUser);
    }

    public void setDependencies(ItemRepository itemRepository, CategoryRepository categoryRepository, User currentUser) {
        archiveMode = false;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.currentUser = currentUser;
        configureNavigation(false);

        org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        configureAdminFormControls();

        if (updateStatusButton != null) {
            org.example.lfrs_group_4_oop.feature.shared.api.util.AnimationUtils.makeTactile(updateStatusButton);
        }
    }

    public void setArchivedItem(ItemDisplayDto item, User currentUser) {
        archiveMode = true;
        itemRepository = null;
        categoryRepository = null;
        this.currentUser = currentUser;
        configureNavigation(true);
        org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        setItem(item);
    }

    private void configureNavigation(boolean archived) {
        boolean administrator = currentUser != null
                && UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole());
        if (navArchived != null) {
            navArchived.setVisible(administrator);
            navArchived.setManaged(administrator);
            setActiveNavigation(navArchived, archived);
        }
        setActiveNavigation(navDashboard, !archived);
    }

    private void setActiveNavigation(Button button, boolean active) {
        if (button == null) return;
        button.getStyleClass().remove(STYLE_ACTIVE);
        if (active) button.getStyleClass().add(STYLE_ACTIVE);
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
            Image image = org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.loadFileImage(item.getImagePath());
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
        if (!archiveMode && currentUser != null && UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole())) {
            adminStatusBox.setVisible(true);
            adminStatusBox.setManaged(true);
            populateAdminEditFields(item);
        } else {
            adminStatusBox.setVisible(false);
            adminStatusBox.setManaged(false);
        }
    }

    private void configureAdminFormControls() {
        if (adminStatusComboBox != null) {
            adminStatusComboBox.setItems(FXCollections.observableArrayList(STATUS_LOST, STATUS_FOUND, "Claimed"));
        }
        if (adminHighValueComboBox != null) {
            adminHighValueComboBox.setItems(FXCollections.observableArrayList("Yes", "No"));
        }
        if (adminLocationComboBox != null) {
            adminLocationComboBox.setItems(FXCollections.observableArrayList(MapZone.values()));
            adminLocationComboBox.setConverter(new StringConverter<>() {
                @Override public String toString(MapZone zone) { return zone == null ? "" : zone.getDisplayName(); }
                @Override public MapZone fromString(String string) { return MapZone.fromDisplayName(string); }
            });
        }
        if (adminCategoryComboBox != null) {
            adminCategoryComboBox.setConverter(new StringConverter<>() {
                @Override public String toString(Category category) { return category == null ? "" : category.getCategoryName(); }
                @Override public Category fromString(String string) { return null; }
            });
        }
        if (categoryRepository != null && adminCategoryComboBox != null) {
            adminCategoryComboBox.setDisable(true);
            FxAsync.onFxSuccess(
                    FxAsync.supply(() -> CategoryCacheService.getCategories(categoryRepository)),
                    this::applyAdminCategories);
        }
    }

    private void applyAdminCategories(List<Category> categories) {
        loadedCategories = categories == null ? List.of() : List.copyOf(categories);
        if (adminCategoryComboBox == null) return;
        adminCategoryComboBox.setDisable(false);
        adminCategoryComboBox.setItems(FXCollections.observableArrayList(loadedCategories));
        selectCategory(editableItem == null ? null : editableItem.getCategoryId(), currentItem == null ? null : currentItem.getCategoryName());
    }

    private void populateAdminEditFields(ItemDisplayDto item) {
        editableItem = loadEditableItem(item);
        selectedImagePath = null;

        if (adminTitleField != null) adminTitleField.setText(valueOrEmpty(editableItem.getTitle()));
        if (adminDescriptionArea != null) adminDescriptionArea.setText(valueOrEmpty(editableItem.getDescription()));
        if (adminStatusComboBox != null) adminStatusComboBox.setValue(editableItem.getStatus());
        if (adminHighValueComboBox != null) {
            adminHighValueComboBox.setValue(editableItem.isHighValue() ? "Yes" : "No");
        }
        if (adminLocationComboBox != null) adminLocationComboBox.setValue(resolveZone(editableItem.getLocation()));
        if (adminImagePathLabel != null) adminImagePathLabel.setText(imageLabelText(editableItem.getImagePath()));
        if (adminSaveStatusLabel != null) {
            adminSaveStatusLabel.setText("");
            adminSaveStatusLabel.setVisible(false);
            adminSaveStatusLabel.setManaged(false);
        }

        updateAdminImagePreview(editableItem.getImagePath());
        selectCategory(editableItem.getCategoryId(), item.getCategoryName());
    }

    private Item loadEditableItem(ItemDisplayDto item) {
        if (itemRepository != null && item.getId() != null) {
            Item found = itemRepository.findById(item.getId());
            if (found != null) return found;
        }
        Item fallback = new Item();
        fallback.setId(item.getId());
        fallback.setTitle(item.getTitle());
        fallback.setDescription(item.getDescription());
        fallback.setImagePath(item.getImagePath());
        fallback.setStatus(item.getStatus());
        fallback.setLocation(item.getLocation());
        return fallback;
    }

    private void selectCategory(Integer categoryId, String categoryName) {
        if (adminCategoryComboBox == null || loadedCategories.isEmpty()) return;
        loadedCategories.stream()
                .filter(category -> categoryId != null && categoryId.equals(category.getId()))
                .findFirst()
                .or(() -> loadedCategories.stream()
                        .filter(category -> categoryName != null && categoryName.equalsIgnoreCase(category.getCategoryName()))
                        .findFirst())
                .ifPresent(adminCategoryComboBox::setValue);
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
        if (archiveMode) {
            SceneManager.showArchivedRecords();
        } else {
            SceneManager.showDashboard(currentUser);
        }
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
    public void onArchivedClick() {
        SceneManager.showArchivedRecords();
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
        onSaveChangesClick();
    }

    @FXML
    public void onSaveChangesClick() {
        if (archiveMode || currentItem == null || itemRepository == null) return;
        if (!validateAdminFields()) return;

        setStatusUpdateLoading(true);
        setAdminMessage("", false);
        Item itemToUpdate = buildUpdatedItem();

        FxAsync.supply(() -> {
                    itemRepository.update(itemToUpdate);
                    return itemToUpdate;
                })
                .whenComplete((updatedItem, throwable) -> FxAsync.runOnFxThread(() -> {
                    setStatusUpdateLoading(false);
                    if (throwable != null) {
                        setAdminMessage("Save failed: " + throwable.getMessage(), true);
                        return;
                    }
                    editableItem = updatedItem;
                    selectedImagePath = null;
                    DashboardCacheService.invalidate();
                    ImageCacheService.invalidate();
                    refreshDisplayAfterSave(updatedItem);
                    setAdminMessage("Changes saved.", true);
                }));
    }

    @FXML
    public void onChangeImageClick() {
        if (archiveMode) return;
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Item Photo");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile == null) return;
        selectedImagePath = selectedFile.getAbsolutePath();
        if (adminImagePathLabel != null) adminImagePathLabel.setText(selectedFile.getName());
        if (adminImagePreview != null) adminImagePreview.setImage(new Image(selectedFile.toURI().toString()));
    }

    private boolean validateAdminFields() {
        if (adminTitleField != null && adminTitleField.getText().trim().isEmpty()) {
            setAdminMessage("Title is required.", true);
            return false;
        }
        if (adminDescriptionArea != null && adminDescriptionArea.getText().trim().isEmpty()) {
            setAdminMessage("Description is required.", true);
            return false;
        }
        return true;
    }

    private Item buildUpdatedItem() {
        Item base = editableItem != null ? editableItem : loadEditableItem(currentItem);
        Item updated = new Item();
        updated.setId(base.getId());
        updated.setReporterId(base.getReporterId());
        updated.setReporterName(base.getReporterName());
        updated.setDateReported(base.getDateReported());
        updated.setTitle(adminTitleField == null ? base.getTitle() : adminTitleField.getText().trim());
        updated.setDescription(adminDescriptionArea == null ? base.getDescription() : adminDescriptionArea.getText().trim());
        updated.setStatus(adminStatusComboBox == null ? base.getStatus() : adminStatusComboBox.getValue());
        Boolean highValue = adminHighValueComboBox == null
                ? base.getHighValue() : Boolean.valueOf("Yes".equals(adminHighValueComboBox.getValue()));
        updated.setHighValue(highValue);
        updated.setLocation(resolveEditedLocation(base.getLocation()));
        Category selectedCategory = adminCategoryComboBox == null ? null : adminCategoryComboBox.getValue();
        updated.setCategoryId(selectedCategory == null ? base.getCategoryId() : selectedCategory.getId());
        updated.setMapZone(adminLocationComboBox == null ? base.getMapZone() : adminLocationComboBox.getValue());

        if (selectedImagePath != null && !selectedImagePath.isBlank()) {
            try {
                updated.setImagePath(copyImageToUploads(new File(selectedImagePath)));
            } catch (Exception e) {
                throw new IllegalStateException("Could not copy selected image.", e);
            }
        } else {
            updated.setImagePath(base.getImagePath());
        }
        return updated;
    }

    private String resolveEditedLocation(String previousLocation) {
        if (adminLocationComboBox == null || adminLocationComboBox.getValue() == null) {
            return previousLocation;
        }
        MapZone selectedZone = adminLocationComboBox.getValue();
        String location = selectedZone.getDisplayName();
        String floorSuffix = extractFloorSuffix(previousLocation);
        if (selectedZone == MapZone.BUILDING && !floorSuffix.isBlank()) {
            location += " - " + floorSuffix;
        }
        return location;
    }

    private String extractFloorSuffix(String location) {
        if (location == null) return "";
        int separator = location.indexOf(" - ");
        return separator < 0 ? "" : location.substring(separator + 3).trim();
    }

    private MapZone resolveZone(String location) {
        if (location == null || location.isBlank()) return MapZone.ALL_ZONES;
        for (MapZone zone : MapZone.values()) {
            if (location.equalsIgnoreCase(zone.getDisplayName())
                    || location.toLowerCase().startsWith(zone.getDisplayName().toLowerCase() + " - ")) {
                return zone;
            }
        }
        return MapZone.ALL_ZONES;
    }

    private void refreshDisplayAfterSave(Item item) {
        titleLabel.setText(item.getTitle());
        descriptionLabel.setText(item.getDescription());
        Category selectedCategory = adminCategoryComboBox == null ? null : adminCategoryComboBox.getValue();
        categoryLabel.setText(selectedCategory == null ? currentItem.getCategoryName() : selectedCategory.getCategoryName());
        locationLabel.setText(item.getLocation());
        statusLabel.setText(item.getStatus());
        applyStatusStyle(item.getStatus());
        if (item.getDateReported() != null) {
            dateLabel.setText(item.getDateReported().format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
        }
        updateContextualInstructions(item.getStatus());
        updateAdminImagePreview(item.getImagePath());
        handleImageRendering(new ItemDisplayDto.Builder()
                .imagePath(item.getImagePath())
                .build());
    }

    private void setStatusUpdateLoading(boolean loading) {
        if (updateStatusButton != null) {
            updateStatusButton.setDisable(loading);
            updateStatusButton.setText(loading ? "Saving..." : "Save Changes");
        }
        if (adminStatusComboBox != null) {
            adminStatusComboBox.setDisable(loading);
        }
        if (adminTitleField != null) adminTitleField.setDisable(loading);
        if (adminDescriptionArea != null) adminDescriptionArea.setDisable(loading);
        if (adminCategoryComboBox != null) adminCategoryComboBox.setDisable(loading);
        if (adminLocationComboBox != null) adminLocationComboBox.setDisable(loading);
    }

    private void updateAdminImagePreview(String imagePath) {
        if (adminImagePreview == null) return;
        Image image = org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.loadFileImage(imagePath);
        adminImagePreview.setImage(image);
    }

    private void setAdminMessage(String message, boolean visible) {
        if (adminSaveStatusLabel == null) return;
        adminSaveStatusLabel.setText(message);
        adminSaveStatusLabel.setVisible(visible);
        adminSaveStatusLabel.setManaged(visible);
    }

    private String copyImageToUploads(File sourceFile) throws Exception {
        if (!sourceFile.exists()) return null;
        File uploadDir = new File("src/main/resources/org/example/lfrs_group_4_oop/images");
        if (!uploadDir.exists()) Files.createDirectories(uploadDir.toPath());

        String extension = "";
        int i = sourceFile.getName().lastIndexOf('.');
        if (i > 0) extension = sourceFile.getName().substring(i);
        String uniqueName = UUID.randomUUID() + extension;

        File destinationFile = new File(uploadDir, uniqueName);
        Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return destinationFile.getPath();
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    private String imageLabelText(String imagePath) {
        if (imagePath == null || imagePath.isBlank()) return "No image selected";
        return new File(imagePath).getName();
    }
}

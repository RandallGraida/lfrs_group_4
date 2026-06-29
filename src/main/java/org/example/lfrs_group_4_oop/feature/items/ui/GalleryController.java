package org.example.lfrs_group_4_oop.feature.items.ui;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField; // Formally used for searchField & now locationFilter
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import javafx.util.StringConverter;
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.domain.MapZone;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.Pane;

public class GalleryController {

    @FXML private TilePane galleryTilePane;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<Category> categoryFilter;
    @FXML private Button searchButton;
    @FXML private Button resetButton;

    @FXML private Button navDashboard;
    @FXML private Button navMyReports;
    @FXML private Button navReport;
    @FXML private Button navGallery;
    @FXML private ImageView headerAvatar;
    @FXML private StackPane navAvatarContainer;

    // FIXED: Swapped from ComboBox<String> to TextField to block dropdown rendering behavior completely
    @FXML private TextField locationFilter;

    private ItemModel itemModel;
    private ItemRepository itemRepository;
    private CategoryRepository categoryRepository;
    private User currentUser;

    // Backing collections tracking state changes internally
    private List<ItemDisplayDto> allGalleryDtos = new ArrayList<>();
    private List<ItemDisplayDto> filteredGalleryDtos = new ArrayList<>();

    public void setDependencies(ItemModel itemModel, ItemRepository itemRepository, CategoryRepository categoryRepository, User currentUser) {
        this.itemModel = itemModel;
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.currentUser = currentUser;

        org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);

        if (searchButton != null) {
            org.example.lfrs_group_4_oop.feature.shared.api.util.AnimationUtils.makeTactile(searchButton);
        }

        // FIXED: Click registration on our placeholder field to intercept user input and trigger the popup map stage
        if (locationFilter != null) {
            locationFilter.setOnMouseClicked(event -> openInteractiveMapModal());
        }

        setupFilters();
        initializeMasterData();
    }

    /**
     * Receives an initial location filter from the interactive campus map.
     */
    public void setInitialLocationFilter(MapZone initialZone) {
        if (locationFilter != null && initialZone != null) {
            locationFilter.setText(initialZone.getDisplayName()); // FIXED: .setValue() to .setText()
            // Immediately apply the filter parameters
            applyFiltersAndSearch();
        }
    }

    /**
     * Cleanly overrides the default view grid to display only the items found by the AI assistant.
     */
    public void displayCustomItemCollection(List<Item> filteredItems) {
        // 1. Clear everything out of memory and off the UI grid canvas workspace
        if (galleryTilePane != null) {
            galleryTilePane.getChildren().clear();
        }
        allGalleryDtos.clear();
        filteredGalleryDtos.clear();

        if (filteredItems == null) return;

        // 2. Map the raw AI matches into DTO data containers using your existing builder structure
        for (Item item : filteredItems) {
            String currentItemCategory = "Others";
            if (categoryRepository != null && item.getCategoryId() != null) {
                Category catEntity = categoryRepository.findById(item.getCategoryId());
                if (catEntity != null && catEntity.getCategoryName() != null) {
                    currentItemCategory = catEntity.getCategoryName();
                }
            }

            String locationString = (item.getMapZone() != null)
                    ? item.getMapZone().getDisplayName()
                    : "Unknown Location";

            ItemDisplayDto dto = new ItemDisplayDto.Builder()
                    .id(item.getId())
                    .title(item.getTitle() != null ? item.getTitle() : "Untitled Item")
                    .description(item.getDescription())
                    .zoneName(locationString)
                    .location(item.getLocation())
                    .status(item.getStatus())
                    .imagePath(item.getImagePath())
                    .rawDate(item.getDateReported())
                    .categoryName(currentItemCategory)
                    .reporterName(item.getReporterName() != null ? item.getReporterName() : "Unknown User")
                    .build();

            // Feed both structural memory layers so the interface filters cleanly if manipulated later
            allGalleryDtos.add(dto);
            filteredGalleryDtos.add(dto);
        }

        // 3. Repaint the visual cards onto the TilePane grid layout!
        renderGalleryUiGrid();
    }

    /**
     * Automatically targets incoming vector parameters sent by the Map interface.
     */
    public void filterByZoneAndFloor(MapZone zone, String floor) {
        if (zone == null) return;

        // Fall back to regular name if no floor is selected, otherwise build the combined string
        String lookupQuery = zone.getDisplayName();
        if (floor != null && !floor.isEmpty()) {
            lookupQuery += " - " + floor;
        }

        // Trigger your internal filter updates using this query string
        if (locationFilter != null) {
            locationFilter.setText(lookupQuery); // FIXED: Set text directly to sync cleanly with map redirections
        }

        applyFiltersAndSearch();
    }

    private void setupFilters() {
        if (statusFilter != null) {
            statusFilter.setItems(FXCollections.observableArrayList("All", "Lost", "Found", "Claimed"));
            statusFilter.setValue("All");
            statusFilter.setOnAction(event -> applyFiltersAndSearch());
        }

        if (categoryFilter != null && categoryRepository != null) {
            List<Category> categories = categoryRepository.findAll();
            Category allCategory = new Category(null, "All Categories");
            categories.addFirst(allCategory);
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
            categoryFilter.setOnAction(event -> applyFiltersAndSearch());
        }

        // REMOVED: Old standard loop block populating string menu arrays into locationFilter ComboBox.
        // The TextField UI layer handles data flow completely via openInteractiveMapModal() callback streams now!
    }

    /**
     * Loads raw items from the DB one time, converts them using your builder, and stores them in memory.
     */
    private void initializeMasterData() {
        allGalleryDtos.clear();
        if (itemRepository == null) return;

        List<Item> rawItems = itemRepository.findAll();
        if (rawItems == null) return;

        for (Item item : rawItems) {
            if (item.getImagePath() == null || item.getImagePath().trim().isEmpty()) {
                continue;
            }

            File imgFile = org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.resolveImageFile(item.getImagePath());
            if (!imgFile.exists()) {
                continue;
            }

            // DYNAMIC DATABASE LOOKUP CHANNELS VIA ID POINTERS
            String currentItemCategory = "Others";
            if (categoryRepository != null && item.getCategoryId() != null) {
                Category catEntity = categoryRepository.findById(item.getCategoryId());
                if (catEntity != null && catEntity.getCategoryName() != null) {
                    currentItemCategory = catEntity.getCategoryName();
                }
            }

            String locationString = (item.getMapZone() != null)
                    ? item.getMapZone().getDisplayName()
                    : "Unknown Location";

            ItemDisplayDto dto = new ItemDisplayDto.Builder()
                    .id(item.getId())
                    .title(item.getTitle() != null ? item.getTitle() : "Untitled Item")
                    .description(item.getDescription())
                    .zoneName(locationString)
                    .location(item.getLocation())
                    .status(item.getStatus())
                    .imagePath(item.getImagePath())
                    .rawDate(item.getDateReported())
                    .categoryName(currentItemCategory)
                    .reporterName(item.getReporterName() != null ? item.getReporterName() : "Unknown User")
                    .build();

            allGalleryDtos.add(dto);
        }

        applyFiltersAndSearch();
    }

    /**
     * Filters the master list based on search keywords and combo box preferences.
     */
    private void applyFiltersAndSearch() {
        filteredGalleryDtos.clear();

        String keyword = (searchField != null) ? searchField.getText().trim().toLowerCase() : "";
        String statusCriterion = (statusFilter != null) ? statusFilter.getValue() : "All";

        Category selectedCategory = (categoryFilter != null) ? categoryFilter.getValue() : null;
        String categoryCriterion = (selectedCategory != null && selectedCategory.getCategoryName() != null)
                ? selectedCategory.getCategoryName()
                : "All Categories";

        // FIXED: Pulled search value text cleanly from TextField using .getText()
        String locationCriterion = (locationFilter != null) ? locationFilter.getText().trim() : "All Locations";

        for (ItemDisplayDto dto : allGalleryDtos) {
            boolean matchesStatus = "All".equalsIgnoreCase(statusCriterion) ||
                    (dto.getStatus() != null && dto.getStatus().equalsIgnoreCase(statusCriterion));

            // Cross-checks the title, description, or detailed location field for the target keyword sequence
            boolean matchesKeyword = keyword.isEmpty() ||
                    (dto.getTitle() != null && dto.getTitle().toLowerCase().contains(keyword)) ||
                    (dto.getDescription() != null && dto.getDescription().toLowerCase().contains(keyword)) ||
                    (dto.getLocation() != null && dto.getLocation().toLowerCase().contains(keyword));

            boolean matchesCategory = "All Categories".equalsIgnoreCase(categoryCriterion) ||
                    (dto.getCategoryName() != null && dto.getCategoryName().equalsIgnoreCase(categoryCriterion));

            // Evaluates location checks dynamically against our string formula values
            boolean matchesLocation = "All Locations".equalsIgnoreCase(locationCriterion) ||
                    (dto.getLocation() != null && dto.getLocation().toLowerCase().contains(locationCriterion.toLowerCase())) ||
                    (dto.getZoneName() != null && dto.getZoneName().toLowerCase().contains(locationCriterion.toLowerCase()));

            // Must satisfy ALL filter rules to render
            if (matchesStatus && matchesKeyword && matchesCategory && matchesLocation) {
                filteredGalleryDtos.add(dto);
            }
        }

        renderGalleryUiGrid();
    }

    /**
     * Repaints the actual visual cards in the TilePane display grid.
     */
    private void renderGalleryUiGrid() {
        galleryTilePane.getChildren().clear();

        if (filteredGalleryDtos.isEmpty()) {
            Label noItemsLabel = new Label("No matching items found.");
            noItemsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B; -fx-font-style: italic;");
            galleryTilePane.getChildren().add(noItemsLabel);
            return;
        }

        for (ItemDisplayDto dto : filteredGalleryDtos) {
            File imgFile = org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.resolveImageFile(dto.getImagePath());

            VBox card = new VBox();
            card.setSpacing(12);
            card.setPadding(new Insets(0, 0, 12, 0));
            card.setPrefWidth(230); card.setMinWidth(230); card.setMaxWidth(230);
            card.setPrefHeight(260); card.setMinHeight(260); card.setMaxHeight(260);
            card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8px; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 12, 0, 0, 4); -fx-cursor: hand; -fx-overflow: hidden;");

            StackPane imgWrapper = new StackPane();
            imgWrapper.setPrefHeight(150); imgWrapper.setMaxHeight(150); imgWrapper.setMinHeight(150);
            imgWrapper.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 8px 8px 0px 0px;");

            ImageView imageView = new ImageView();
            imageView.setFitWidth(230);
            imageView.setFitHeight(150);
            imageView.setPreserveRatio(true);
            imageView.setImage(new Image(imgFile.toURI().toString()));

            StackPane.setAlignment(imageView, javafx.geometry.Pos.CENTER);
            imgWrapper.getChildren().add(imageView);

            VBox textContainer = new VBox();
            textContainer.setSpacing(4);
            textContainer.setPadding(new Insets(0, 12, 0, 12));

            Label titleLabel = new Label(dto.getTitle());
            titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #1E293B;");
            titleLabel.setWrapText(false);

            Label descLabel = new Label(dto.getDescription());
            descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            descLabel.setWrapText(true);
            descLabel.setPrefHeight(34); descLabel.setMaxHeight(34);

            textContainer.getChildren().addAll(titleLabel, descLabel);
            card.getChildren().addAll(imgWrapper, textContainer);

            card.setOnMouseClicked(event -> {
                SceneManager.showItemDetails(dto, currentUser);
            });

            galleryTilePane.getChildren().add(card);
        }
    }

    private void openInteractiveMapModal() {
        try {
            // 1. Create a cute container panel for the mini-map dropdown
            VBox popupContainer = new VBox();
            popupContainer.setSpacing(10);
            popupContainer.setPadding(new Insets(12));
            popupContainer.setStyle(
                    "-fx-background-color: #FFFFFF; " +
                            "-fx-background-radius: 12px; " +
                            "-fx-border-color: #E2E8F0; " +
                            "-fx-border-width: 1.5px; " +
                            "-fx-border-radius: 12px; " +
                            "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.12), 12, 0, 0, 4);"
            );

            // Header label inside the popup to make it look premium
            Label hintLabel = new Label("Select Location Filter:");
            hintLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1E293B;");
            popupContainer.getChildren().add(hintLabel);

            // 2. Load just the raw map graphic layout asset
            String path = "/org/example/lfrs_group_4_oop/images/image_f887a4.png";
            java.net.URL imageUrl = getClass().getResource(path);
            if (imageUrl == null) {
                System.err.println("Popup map asset not found: " + path);
                return;
            }

            // Display the map cleanly at a stable mini-size (e.g., 380px wide)
            ImageView mapImage = new ImageView(new Image(imageUrl.toExternalForm()));
            mapImage.setFitWidth(380);
            mapImage.setPreserveRatio(true);

            // 3. Layer transparent, clickable anchor shapes right over your map zones
            Pane mapStack = new Pane();
            mapStack.getChildren().add(mapImage);

            // Lightweight JavaFX Popup manager
            javafx.stage.Popup miniMapPopup = new javafx.stage.Popup();
            miniMapPopup.getContent().add(popupContainer);
            miniMapPopup.setAutoHide(true);

            // Helper interface to quickly map interactive zone squares over the image layout
            // (x, y, width, height, location string value returned)
            addMiniZone(mapStack, miniMapPopup, 15, 15, 115, 310, "Building (Main Complex)", true);
            addMiniZone(mapStack, miniMapPopup, 150, 15, 90, 180, "Kubos & Leon Arcillas", false);
            addMiniZone(mapStack, miniMapPopup, 245, 15, 120, 140, "Parking and Gate Lot", false);
            addMiniZone(mapStack, miniMapPopup, 150, 200, 90, 125, "Near Court", false);
            addMiniZone(mapStack, miniMapPopup, 245, 200, 120, 125, "Sports Court Arena", false);
            addMiniZone(mapStack, miniMapPopup, 35, 335, 200, 35, "Campus Canteen", false);

            popupContainer.getChildren().add(mapStack);

            // 4. Anchor it flawlessly right beneath the location filter text field box
            javafx.geometry.Bounds bounds = locationFilter.localToScreen(locationFilter.getBoundsInLocal());
            if (bounds != null) {
                miniMapPopup.show(locationFilter, bounds.getMinX(), bounds.getMaxY() + 4);
            }

        } catch (Exception e) {
            System.err.println("Could not compile mini popup engine: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a clean, styled click overlay region directly on top of the mini map.
     */
    private void addMiniZone(Pane container, javafx.stage.Popup popup, double x, double y, double w, double h, String locationName, boolean isBuilding) {
        javafx.scene.shape.Rectangle clickOverlay = new javafx.scene.shape.Rectangle(x, y, w, h);

        // Idle state: perfectly clear invisible box
        clickOverlay.setStyle("-fx-fill: rgba(255, 255, 255, 0.01); -fx-cursor: hand;");

        // Hover effect: clean highlight line matching your application accent color matrix
        clickOverlay.setOnMouseEntered(e -> clickOverlay.setStyle("-fx-fill: rgba(194, 39, 39, 0.15); -fx-stroke: #C22727; -fx-stroke-width: 1.5px; -fx-cursor: hand;"));
        clickOverlay.setOnMouseExited(e -> clickOverlay.setStyle("-fx-fill: rgba(255, 255, 255, 0.01); -fx-stroke: transparent;"));

        clickOverlay.setOnMouseClicked(event -> {
            if (isBuilding) {
                // Trigger your quick ChoiceDialog if they click the Main Complex building space
                List<String> floors = List.of("1st Floor", "2nd Floor", "3rd Floor", "4th Floor");
                javafx.scene.control.ChoiceDialog<String> floorDialog = new javafx.scene.control.ChoiceDialog<>("1st Floor", floors);
                floorDialog.setTitle("Floor Selection");
                floorDialog.setHeaderText("Building (Main Complex)");
                floorDialog.setContentText("Select level:");

                floorDialog.showAndWait().ifPresent(selectedFloor -> {
                    locationFilter.setText("Building (Main Complex) - " + selectedFloor);
                    applyFiltersAndSearch();
                    popup.hide();
                });
            } else {
                // Plain zones just update the search filter instantly and drop out
                locationFilter.setText(locationName);
                applyFiltersAndSearch();
                popup.hide();
            }
        });

        container.getChildren().add(clickOverlay);
    }    // --- Interactive Search Form FXML Actions ---

    @FXML
    public void onSearchClick() {
        applyFiltersAndSearch();
    }

    @FXML
    public void onResetClick() {
        if (searchField != null) searchField.clear();
        if (statusFilter != null) statusFilter.setValue("All");
        if (categoryFilter != null) categoryFilter.getSelectionModel().selectFirst();

        // FIXED: Resetting string text explicitly for TextField implementation logic rule matching
        if (locationFilter != null) {
            locationFilter.setText("All Locations");
        }
        applyFiltersAndSearch();
    }

    // --- Global Navigation Links ---
    @FXML public void onDashboardClick() { SceneManager.showDashboard(currentUser); }
    @FXML public void onMyReportsClick() { SceneManager.showMyReports(); }
    @FXML public void onReportClick() { SceneManager.showReport(); }
    @FXML public void onGalleryClick() { /* Do nothing - already here */ }
    @FXML public void onProfileClick() { SceneManager.showProfile(); }
    @FXML public void onMapClick() { SceneManager.showMap(currentUser); }
    @FXML public void onArchivedClick() { SceneManager.showArchivedRecords(); }
}

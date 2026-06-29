package org.example.lfrs_group_4_oop.feature.items.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import com.github.sarxos.webcam.Webcam;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Polygon;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.domain.MapZone;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.support.CategoryCacheService;
import org.example.lfrs_group_4_oop.feature.reporting.api.support.DashboardCacheService;
import org.example.lfrs_group_4_oop.feature.shared.api.util.FxAsync;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Controller responsible for managing the Report Item view.
 * Handles dynamic vector visual inputs, adaptive user authorization modes,
 * interactive floor prompt queries, graphical modal operations, and non-blocking multi-threading.
 */
public class ReportController {

    @FXML private Label mainFormHeaderLabel;
    @FXML private ToggleGroup reportTypeGroup;
    @FXML private ToggleButton btnLost;
    @FXML private ToggleButton btnFound;

    // Core Panels
    @FXML private VBox lostItemForm;
    @FXML private VBox adminFoundForm;
    @FXML private VBox foundItemInstruction;
    @FXML private VBox lostItemInstruction;
    @FXML private ComboBox<String> highValueComboBox;
    @FXML private Label highValueErrorLabel;
    @FXML private Label statusLabel;

    // Student Controls
    @FXML private TextField titleField;
    @FXML private TextArea descriptionField;
    @FXML private ComboBox<Category> categoryComboBox;
    @FXML private ComboBox<MapZone> locationComboBox;
    @FXML private ComboBox<String> studentFloorComboBox;
    @FXML private Label imagePathLabel;
    @FXML private ImageView uploadPreview;
    @FXML private Label uploadIcon;
    @FXML private VBox uploadInstructions;

    // Admin Controls
    @FXML private TextField adminTitleField;
    @FXML private ComboBox<Category> adminCategoryComboBox;
    @FXML private ComboBox<MapZone> adminLocationComboBox;
    @FXML private TextArea adminDescriptionField;

    // Interactive UI Labels
    @FXML private Label studentMapLocationDisplayLabel;
    @FXML private Label adminMapLocationDisplayLabel;

    // Inline form validation error labels (no popup alerts)
    @FXML private Label locationErrorLabel;
    @FXML private Label adminLocationErrorLabel;

    // FXML Premium Graphic Overlay Links
    @FXML private VBox customOverlay;
    @FXML private Label overlayIconLabel;
    @FXML private Label overlayHeaderLabel;
    @FXML private Label overlayMessageLabel;

    // Vector Node Elements
    @FXML private Polygon studentZoneMainBuilding;
    @FXML private Polygon studentZoneKubos;
    @FXML private Polygon studentZoneNearCourt;
    @FXML private Polygon studentZoneParking;
    @FXML private Polygon studentZoneCourt;
    @FXML private Polygon studentZoneCanteen;

    @FXML private Polygon adminZoneMainBuilding;
    @FXML private Polygon adminZoneKubos;
    @FXML private Polygon adminZoneNearCourt;
    @FXML private Polygon adminZoneParking;
    @FXML private Polygon adminZoneCourt;
    @FXML private Polygon adminZoneCanteen;

    @FXML private ImageView headerAvatar;
    @FXML @SuppressWarnings("unused") private Button navDashboard;
    @FXML @SuppressWarnings("unused") private Button navMyReports;
    @FXML private Button navArchived;
    @FXML @SuppressWarnings("unused") private Button navReport;
    @FXML @SuppressWarnings("unused") private StackPane navAvatarContainer;

    @FXML private ImageView adminUploadPreview;
    @FXML private Label adminUploadIcon;
    @FXML private VBox adminUploadInstructions;
    @FXML private Label adminImagePathLabel;

    @FXML private Button submitButton; // Used for multi-threaded state transitions
    @FXML private Button adminSubmitButton; // Tracked loading button

    // Internal State Tracking Data Layers
    private String adminSelectedImagePath;
    private MapZone activeStudentSelectedZone;
    private MapZone activeAdminSelectedZone;
    private String studentSelectedFloor = "";
    private String adminSelectedFloor = "";

    private ItemModel itemModel;
    private CategoryRepository categoryRepository;
    private User currentUser;
    private String selectedImagePath;

    // Live Streaming Camera Hardware Configurations
    private Webcam selectedWebcam = null;
    private final AtomicBoolean isCameraRunning = new AtomicBoolean(false);

    // No-arg constructor required for JavaFX Initialization Cycles
    public ReportController() {
    }

    @FXML
    public void initialize() {
        if (locationComboBox != null) {
            locationComboBox.setItems(FXCollections.observableArrayList(MapZone.values()));
            locationComboBox.setConverter(new StringConverter<MapZone>() {
                @Override public String toString(MapZone zone) { return zone == null ? null : zone.getDisplayName(); }
                @Override public MapZone fromString(String string) { return null; }
            });
        }
        if (studentFloorComboBox != null) {
            studentFloorComboBox.setItems(FXCollections.observableArrayList("1st Floor", "2nd Floor", "3rd Floor", "4th Floor"));
            studentFloorComboBox.valueProperty().addListener((obs, oldValue, newValue) -> {
                studentSelectedFloor = newValue == null ? "" : newValue;
                updateStudentSelectedZoneLabel();
            });
        }
        if (highValueComboBox != null) {
            highValueComboBox.setItems(FXCollections.observableArrayList("Yes", "No"));
        }

        if (adminLocationComboBox != null) {
            adminLocationComboBox.setItems(FXCollections.observableArrayList(MapZone.values()));
            adminLocationComboBox.setConverter(new StringConverter<MapZone>() {
                @Override public String toString(MapZone zone) { return zone == null ? null : zone.getDisplayName(); }
                @Override public MapZone fromString(String string) { return null; }
            });
        }

        if (reportTypeGroup != null) {
            reportTypeGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal == null) {
                    oldVal.setSelected(true);
                    return;
                }
                updateFormVisibility();
            });
        }
    }

    public void setDependencies(ItemModel itemModel, CategoryRepository categoryRepository, User currentUser) {
        this.itemModel = itemModel;
        this.categoryRepository = categoryRepository;
        this.currentUser = currentUser;
        if (navArchived != null) {
            boolean admin = currentUser != null && UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole());
            navArchived.setVisible(admin);
            navArchived.setManaged(admin);
        }

        org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        initializeFormLists();
        updateFormVisibility();
    }

    private void initializeFormLists() {
        StringConverter<Category> categoryConverter = new StringConverter<>() {
            @Override public String toString(Category cat) { return cat == null ? "" : cat.getCategoryName(); }
            @Override public Category fromString(String str) { return null; }
        };

        if (categoryComboBox != null) categoryComboBox.setConverter(categoryConverter);
        if (adminCategoryComboBox != null) adminCategoryComboBox.setConverter(categoryConverter);

        // Uses asynchronous cache lookup from your friend's repository system
        if (categoryComboBox != null) categoryComboBox.setDisable(true);
        if (adminCategoryComboBox != null) adminCategoryComboBox.setDisable(true);
        if (categoryComboBox == null && adminCategoryComboBox == null) return;
        FxAsync.onFxSuccess(
                FxAsync.supply(() -> CategoryCacheService.getCategories(categoryRepository)),
                this::applyCategoriesToComboBoxes);
    }

    private void applyCategoriesToComboBoxes(List<Category> categories) {
        if (categoryComboBox != null) categoryComboBox.setDisable(false);
        if (adminCategoryComboBox != null) adminCategoryComboBox.setDisable(false);
        if (!categories.isEmpty()) {
            if (categoryComboBox != null) {
                categoryComboBox.setItems(FXCollections.observableArrayList(categories));
                categoryComboBox.setValue(categories.get(0));
            }

            if (adminCategoryComboBox != null) {
                adminCategoryComboBox.setItems(FXCollections.observableArrayList(categories));
                adminCategoryComboBox.setValue(categories.get(0));
            }
        }
    }

    private void updateFormVisibility() {
        if (currentUser == null) return;

        boolean isLostSelected = btnLost.isSelected();
        if (isLostSelected) {
            if (mainFormHeaderLabel != null) mainFormHeaderLabel.setText("Report an Item");
            boolean admin = UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole());
            lostItemForm.setVisible(admin); lostItemForm.setManaged(admin);
            if (lostItemInstruction != null) {
                lostItemInstruction.setVisible(!admin); lostItemInstruction.setManaged(!admin);
            }
            if (adminFoundForm != null) {
                adminFoundForm.setVisible(false); adminFoundForm.setManaged(false);
            }
            if (foundItemInstruction != null) {
                foundItemInstruction.setVisible(false); foundItemInstruction.setManaged(false);
            }
        } else {
            if (mainFormHeaderLabel != null) mainFormHeaderLabel.setText("Found Item Instructions");
            lostItemForm.setVisible(false); lostItemForm.setManaged(false);
            if (lostItemInstruction != null) {
                lostItemInstruction.setVisible(false); lostItemInstruction.setManaged(false);
            }
            if (adminFoundForm != null) {
                adminFoundForm.setVisible(false); adminFoundForm.setManaged(false);
            }
            if (foundItemInstruction != null) {
                foundItemInstruction.setVisible(true); foundItemInstruction.setManaged(true);
            }
        }
    }

    private void handleDeviceUploadForUser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Item Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            selectedImagePath = selectedFile.getAbsolutePath();
            imagePathLabel.setText(selectedFile.getName());

            try {
                Image previewImg = new Image(selectedFile.toURI().toString());
                uploadPreview.setImage(previewImg);
                uploadPreview.setVisible(true); uploadPreview.setManaged(true);
            } catch (Exception e) {
                System.err.println("Could not render image preview: " + e.getMessage());
            }
        }
    }

    private void handleDeviceUploadForAdmin() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Found Item Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            adminSelectedImagePath = selectedFile.getAbsolutePath();
            adminImagePathLabel.setText(selectedFile.getName());

            try {
                Image previewImg = new Image(selectedFile.toURI().toString());
                adminUploadPreview.setImage(previewImg);

                adminUploadIcon.setVisible(false); adminUploadIcon.setManaged(false);
                adminUploadInstructions.setVisible(false); adminUploadInstructions.setManaged(false);
                adminUploadPreview.setVisible(true); adminUploadPreview.setManaged(true);
            } catch (Exception e) {
                System.err.println("Could not render admin image preview: " + e.getMessage());
            }
        }
    }

    // ==========================================
    // 🗺️ INTERACTIVE MAP VECTOR ROUTINES
    // ==========================================
    @FXML
    private void onMapZoneHover(MouseEvent event) {
        Polygon hoveredPolygon = (Polygon) event.getSource();
        hoveredPolygon.setStyle("-fx-fill: rgba(139, 0, 0, 0.35); -fx-stroke: #8B0000; -fx-stroke-width: 1px; -fx-cursor: hand;");
    }

    @FXML
    private void onMapZoneExit(MouseEvent event) {
        Polygon activePolygon = (Polygon) event.getSource();
        String id = activePolygon.getId();
        MapZone targetZone = determineZoneFromNodeId(id);

        if (id.startsWith("student") && targetZone == activeStudentSelectedZone) {
            activePolygon.setStyle("-fx-fill: rgba(139, 0, 0, 0.5); -fx-stroke: #8B0000; -fx-stroke-width: 2px;");
        } else if (id.startsWith("admin") && targetZone == activeAdminSelectedZone) {
            activePolygon.setStyle("-fx-fill: rgba(139, 0, 0, 0.5); -fx-stroke: #8B0000; -fx-stroke-width: 2px;");
        } else {
            activePolygon.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
        }
    }

    @FXML
    private void onMapZoneSelected(MouseEvent event) {
        Polygon clickedPolygon = (Polygon) event.getSource();
        String id = clickedPolygon.getId();
        MapZone selectedZone = determineZoneFromNodeId(id);

        if (selectedZone == null) return;

        if (id.startsWith("student")) {
            activeStudentSelectedZone = selectedZone;
            locationComboBox.setValue(selectedZone);
            updateStudentFloorSelectorVisibility();
            updateStudentSelectedZoneLabel();
            // Clear inline error as user has now selected a zone
            if (locationErrorLabel != null) {
                locationErrorLabel.setVisible(false);
                locationErrorLabel.setManaged(false);
            }

            clearPolygonHighlights("student", clickedPolygon);
            clickedPolygon.setStyle("-fx-fill: rgba(139, 0, 0, 0.5); -fx-stroke: #8B0000; -fx-stroke-width: 2px;");
        } else if (id.startsWith("admin")) {
            activeAdminSelectedZone = selectedZone;
            adminSelectedFloor = "";
            adminLocationComboBox.setValue(selectedZone);

            String labelText = "Selected Zone: " + selectedZone.getDisplayName();
            if (!adminSelectedFloor.isEmpty()) labelText += " (" + adminSelectedFloor + ")";
            adminMapLocationDisplayLabel.setText(labelText);
            // Clear inline error as user has now selected a zone
            if (adminLocationErrorLabel != null) {
                adminLocationErrorLabel.setVisible(false);
                adminLocationErrorLabel.setManaged(false);
            }

            clearPolygonHighlights("admin", clickedPolygon);
            clickedPolygon.setStyle("-fx-fill: rgba(139, 0, 0, 0.5); -fx-stroke: #8B0000; -fx-stroke-width: 2px;");
        }
    }

    private void updateStudentFloorSelectorVisibility() {
        boolean showFloorSelector = activeStudentSelectedZone == MapZone.BUILDING;
        if (studentFloorComboBox != null) {
            studentFloorComboBox.setVisible(showFloorSelector);
            studentFloorComboBox.setManaged(showFloorSelector);
            if (showFloorSelector) {
                if (studentFloorComboBox.getValue() == null) {
                    studentFloorComboBox.setValue("1st Floor");
                } else {
                    studentSelectedFloor = studentFloorComboBox.getValue();
                }
            } else {
                studentFloorComboBox.setValue(null);
                studentSelectedFloor = "";
            }
        } else if (!showFloorSelector) {
            studentSelectedFloor = "";
        }
    }

    private void updateStudentSelectedZoneLabel() {
        if (studentMapLocationDisplayLabel == null) {
            return;
        }
        if (activeStudentSelectedZone == null) {
            studentMapLocationDisplayLabel.setText("Selected Zone: None Selected");
            return;
        }
        String labelText = "Selected Zone: " + activeStudentSelectedZone.getDisplayName();
        if (!studentSelectedFloor.isEmpty()) labelText += " (" + studentSelectedFloor + ")";
        studentMapLocationDisplayLabel.setText(labelText);
    }

    private void clearPolygonHighlights(String prefix, Polygon exception) {
        if ("student".equals(prefix)) {
            if (studentZoneMainBuilding != exception) studentZoneMainBuilding.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (studentZoneKubos != exception) studentZoneKubos.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (studentZoneNearCourt != exception) studentZoneNearCourt.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (studentZoneParking != exception) studentZoneParking.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (studentZoneCourt != exception) studentZoneCourt.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (studentZoneCanteen != exception) studentZoneCanteen.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
        } else {
            if (adminZoneMainBuilding != exception) adminZoneMainBuilding.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (adminZoneKubos != exception) adminZoneKubos.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (adminZoneNearCourt != exception) adminZoneNearCourt.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (adminZoneParking != exception) adminZoneParking.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (adminZoneCourt != exception) adminZoneCourt.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
            if (adminZoneCanteen != exception) adminZoneCanteen.setStyle("-fx-fill: transparent; -fx-stroke: transparent;");
        }
    }

    private MapZone determineZoneFromNodeId(String fxId) {
        if (fxId == null) return null;
        String localizedKey = fxId.replace("studentZone", "").replace("adminZone", "");
        return switch (localizedKey) {
            case "MainBuilding" -> MapZone.BUILDING;
            case "Kubos"        -> MapZone.KUBOS_LEON_ARCILLAS;
            case "NearCourt"    -> MapZone.NEAR_COURT;
            case "Court"        -> MapZone.COURT;
            case "Parking"      -> MapZone.PARKING_GATE;
            case "Canteen"      -> MapZone.CANTEEN;
            default -> null;
        };
    }

    // ==========================================
    //  ⚡ ASYNC MULTI-THREADED SUBMIT OPS (GitHub Merge)
    // ==========================================
    @FXML
    public void onSubmitClick() {
        if (currentUser == null || !UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole())) {
            if (statusLabel != null) {
                statusLabel.setText("Only administrators can register lost items.");
                statusLabel.setVisible(true);
                statusLabel.setManaged(true);
            }
            return;
        }
        if (highValueComboBox == null || highValueComboBox.getValue() == null) {
            if (highValueErrorLabel != null) {
                highValueErrorLabel.setVisible(true);
                highValueErrorLabel.setManaged(true);
            }
            return;
        }
        if (highValueErrorLabel != null) {
            highValueErrorLabel.setVisible(false);
            highValueErrorLabel.setManaged(false);
        }
        MapZone selectedZone = locationComboBox.getValue();
        if (selectedZone == null) {
            if (locationErrorLabel != null) {
                locationErrorLabel.setVisible(true);
                locationErrorLabel.setManaged(true);
            }
            return;
        }
        // Hide inline error once a valid zone is confirmed
        if (locationErrorLabel != null) {
            locationErrorLabel.setVisible(false);
            locationErrorLabel.setManaged(false);
        }

        setStudentLoadingState(true);

        // Move all I/O, database actions, and image copying tasks onto an asynchronous background task pool
        FxAsync.supply(() -> {
            Item item = new Item();
            item.setTitle(titleField.getText());
            item.setDescription(descriptionField.getText());
            item.setStatus(ItemModel.STATUS_LOST);
            item.setHighValue("Yes".equals(highValueComboBox.getValue()));
            item.setMapZone(selectedZone);

            String metaLocation = selectedZone.getDisplayName();
            if (selectedZone == MapZone.BUILDING && studentSelectedFloor.isBlank()) {
                throw new IllegalStateException("Please select the Main Building floor.");
            }
            if (!studentSelectedFloor.isEmpty()) metaLocation += " - " + studentSelectedFloor;
            item.setLocation(metaLocation);
            item.setDateReported(LocalDateTime.now());

            if (selectedImagePath != null) {
                try {
                    item.setImagePath(copyImageToUploads(new File(selectedImagePath)));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                item.setImagePath(null);
            }

            Category selectedCategory = categoryComboBox.getValue();
            if (selectedCategory != null) item.setCategoryId(selectedCategory.getId());
            if (currentUser != null) item.setReporterId(currentUser.getId());

            itemModel.registerItem(item, currentUser);
            return item;
        }).whenComplete((item, throwable) -> FxAsync.runOnFxThread(() -> {
            setStudentLoadingState(false);
            if (throwable != null) {
                showErrorAlert("Submission Error", "Could not save the report", throwable.getMessage());
                return;
            }
            DashboardCacheService.invalidate();
            showCustomSuccessOverlay("🎉", "Report Submitted!", "Your lost item notice has been broadcasted to the system feed logs.");
            resetStudentForm();
        }));
    }

    @FXML
    public void onAdminSubmitFoundClick() {
        MapZone selectedZone = adminLocationComboBox.getValue();
        if (selectedZone == null) {
            if (adminLocationErrorLabel != null) {
                adminLocationErrorLabel.setVisible(true);
                adminLocationErrorLabel.setManaged(true);
            }
            return;
        }
        // Hide inline error once a valid zone is confirmed
        if (adminLocationErrorLabel != null) {
            adminLocationErrorLabel.setVisible(false);
            adminLocationErrorLabel.setManaged(false);
        }

        setAdminLoadingState(true);

        FxAsync.supply(() -> {
            Item item = new Item();
            item.setTitle(adminTitleField.getText());
            item.setDescription(adminDescriptionField.getText());
            item.setStatus("Found");
            item.setHighValue(false);
            item.setMapZone(selectedZone);

            String metaLocation = selectedZone.getDisplayName();
            if (!adminSelectedFloor.isEmpty()) metaLocation += " - " + adminSelectedFloor;
            item.setLocation(metaLocation);
            item.setDateReported(LocalDateTime.now());

            if (adminSelectedImagePath != null) {
                try {
                    item.setImagePath(copyImageToUploads(new File(adminSelectedImagePath)));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            } else {
                item.setImagePath(null);
            }

            Category selectedCategory = adminCategoryComboBox.getValue();
            if (selectedCategory != null) item.setCategoryId(selectedCategory.getId());
            if (currentUser != null) item.setReporterId(currentUser.getId());

            itemModel.registerItem(item);
            return item;
        }).whenComplete((item, throwable) -> FxAsync.runOnFxThread(() -> {
            setAdminLoadingState(false);
            if (throwable != null) {
                showErrorAlert("System Catalog Exception", "Could not commit asset entry", throwable.getMessage());
                return;
            }
            DashboardCacheService.invalidate();
            resetAdminForm();
            showCustomSuccessOverlay("🏢", "Asset Cataloged!", "The discovered asset item has been recorded directly inside central database structures.");
        }));
    }

    private void setStudentLoadingState(boolean loading) {
        if (submitButton != null) {
            submitButton.setDisable(loading);
            submitButton.setText(loading ? "Saving..." : "Submit");
        }
    }

    private void setAdminLoadingState(boolean loading) {
        if (adminSubmitButton != null) {
            adminSubmitButton.setDisable(loading);
            adminSubmitButton.setText(loading ? "Cataloging..." : "Catalog Found Item");
        }
    }

    // ==========================================
    // 📸 LIVE WEBCAM CAPTURE ENGINE ROUTINES
    // ==========================================
    private void openLiveCameraCaptureModal(boolean isAdmin) {
        selectedWebcam = Webcam.getDefault();
        if (selectedWebcam == null) {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR, "No native webcam hardware found on this machine.");
            errorAlert.showAndWait();
            return;
        }

        selectedWebcam.setViewSize(com.github.sarxos.webcam.WebcamResolution.VGA.getSize());

        Stage cameraStage = new Stage();
        cameraStage.setTitle("LFRS Live Capture Engine");
        cameraStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
        cameraStage.setResizable(false);

        VBox viewRoot = new VBox(15);
        viewRoot.setAlignment(Pos.CENTER);
        viewRoot.setPadding(new Insets(20));
        viewRoot.setStyle("-fx-background-color: #1E293B;");

        ImageView liveStreamView = new ImageView();
        liveStreamView.setFitWidth(400);
        liveStreamView.setPreserveRatio(true);

        Button snapButton = new Button("📸 Capture Frame Snapshot");
        snapButton.setStyle("-fx-background-color: #C22727; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 6; -fx-cursor: hand;");

        viewRoot.getChildren().addAll(liveStreamView, snapButton);
        cameraStage.setScene(new Scene(viewRoot, 450, 420));

        try {
            selectedWebcam.open();
            isCameraRunning.set(true);
        } catch (Exception e) {
            showErrorAlert("Hardware Locking Failure", "Camera in Use", "Could not capture system camera thread lock. Verify other background applications are shut down.");
            return;
        }

        Thread videoStreamWorker = new Thread(() -> {
            while (isCameraRunning.get()) {
                try {
                    BufferedImage rawFrameImage = selectedWebcam.getImage();
                    if (rawFrameImage != null) {
                        Image fxFrame = SwingFXUtils.toFXImage(rawFrameImage, null);
                        Platform.runLater(() -> liveStreamView.setImage(fxFrame));
                    }
                    Thread.sleep(33);
                } catch (Exception ex) {
                    System.err.println("Stream worker error: " + ex.getMessage());
                }
            }
        });
        videoStreamWorker.setDaemon(true);
        videoStreamWorker.start();

        snapButton.setOnAction(event -> {
            BufferedImage finalizedCapturedMatrix = selectedWebcam.getImage();
            if (finalizedCapturedMatrix != null) {
                try {
                    File tempCamFile = File.createTempFile("LFRS_SNAP_", ".jpg");
                    javax.imageio.ImageIO.write(finalizedCapturedMatrix, "jpg", tempCamFile);

                    Image snappedResultImage = SwingFXUtils.toFXImage(finalizedCapturedMatrix, null);

                    if (isAdmin) {
                        adminSelectedImagePath = tempCamFile.getAbsolutePath();
                        adminImagePathLabel.setText(tempCamFile.getName());
                        adminUploadPreview.setImage(snappedResultImage);

                        adminUploadIcon.setVisible(false); adminUploadIcon.setManaged(false);
                        adminUploadInstructions.setVisible(false); adminUploadInstructions.setManaged(false);
                        adminUploadPreview.setVisible(true); adminUploadPreview.setManaged(true);
                    } else {
                        selectedImagePath = tempCamFile.getAbsolutePath();
                        imagePathLabel.setText(tempCamFile.getName());
                        uploadPreview.setImage(snappedResultImage);
                        uploadPreview.setVisible(true); uploadPreview.setManaged(true);
                    }
                } catch (Exception e) {
                    System.err.println("Failed to write webcam snapshot image cache asset file: " + e.getMessage());
                }
            }

            closeWebcamHardwareChannel();
            cameraStage.close();
        });

        cameraStage.setOnCloseRequest(event -> closeWebcamHardwareChannel());
        cameraStage.showAndWait();
    }

    private void closeWebcamHardwareChannel() {
        isCameraRunning.set(false);
        if (selectedWebcam != null && selectedWebcam.isOpen()) {
            selectedWebcam.close();
        }
    }

    // ==========================================
    // 🖼️ IMAGE HANDLING & MANAGEMENT UTILITIES
    // ==========================================
    @FXML
    public void onSelectImageClick() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Select Image Source");
        alert.setHeaderText("How would you like to add an image?");
        alert.setContentText("Choose an option:");

        ButtonType cameraBtn = new ButtonType("📸 Take Photo");
        ButtonType galleryBtn = new ButtonType("📁 Browse Files");
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(cameraBtn, galleryBtn, cancelBtn);

        alert.showAndWait().ifPresent(response -> {
            if (response == cameraBtn) {
                openLiveCameraCaptureModal(false); // Launches your webcam routine!
            } else if (response == galleryBtn) {
                handleDeviceUploadForUser();       // Falls back to your file explorer code
            }
        });
    }

    @FXML
    public void onAdminSelectImageClick() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Select Image Source");
        alert.setHeaderText("How would you like to add an item image?");
        alert.setContentText("Choose an option:");

        ButtonType cameraBtn = new ButtonType("📸 Take Photo");
        ButtonType galleryBtn = new ButtonType("📁 Browse Files");
        ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(cameraBtn, galleryBtn, cancelBtn);

        alert.showAndWait().ifPresent(response -> {
            if (response == cameraBtn) {
                openLiveCameraCaptureModal(true);  // Launches your admin webcam routine!
            } else if (response == galleryBtn) {
                handleDeviceUploadForAdmin();      // Falls back to your admin explorer code
            }
        });
    }

    private String copyImageToUploads(File sourceFile) throws Exception {
        if (!sourceFile.exists()) return null;
        File uploadDir = new File("src/main/resources/org/example/lfrs_group_4_oop/images");
        if (!uploadDir.exists()) uploadDir.mkdirs();

        String extension = "";
        int i = sourceFile.getName().lastIndexOf('.');
        if (i > 0) extension = sourceFile.getName().substring(i);
        String uniqueName = UUID.randomUUID().toString() + extension;

        File destinationFile = new File(uploadDir, uniqueName);
        Files.copy(sourceFile.toPath(), destinationFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return destinationFile.getPath();
    }

    // ==========================================
    // 🧼 VIEW RESET & POPUP PANEL UTILITIES
    // ==========================================
    private void resetStudentForm() {
        if (highValueComboBox != null) highValueComboBox.setValue(null);
        titleField.clear();
        descriptionField.clear();
        selectedImagePath = null;
        imagePathLabel.setText("No file selected");
        uploadPreview.setImage(null);
        uploadPreview.setVisible(false); uploadPreview.setManaged(false);
        uploadIcon.setVisible(true); uploadIcon.setManaged(true);
        uploadInstructions.setVisible(true); uploadInstructions.setManaged(true);
        activeStudentSelectedZone = null;
        studentSelectedFloor = "";
        studentMapLocationDisplayLabel.setText("Selected Zone: None Selected");
        if (studentFloorComboBox != null) {
            studentFloorComboBox.setValue(null);
            studentFloorComboBox.setVisible(false);
            studentFloorComboBox.setManaged(false);
        }
        clearPolygonHighlights("student", null);
    }

    private void resetAdminForm() {
        adminTitleField.clear();
        adminDescriptionField.clear();
        adminSelectedImagePath = null;
        adminImagePathLabel.setText("No file selected");

        adminUploadPreview.setImage(null);
        adminUploadPreview.setVisible(false); adminUploadPreview.setManaged(false);
        adminUploadIcon.setVisible(true); adminUploadIcon.setManaged(true);
        adminUploadInstructions.setVisible(true); adminUploadInstructions.setManaged(true);
        activeAdminSelectedZone = null;
        adminSelectedFloor = "";
        adminMapLocationDisplayLabel.setText("Selected Zone: None Selected");
        clearPolygonHighlights("admin", null);
    }

    private void showCustomSuccessOverlay(String icon, String header, String body) {
        if (customOverlay != null) {
            overlayIconLabel.setText(icon);
            overlayHeaderLabel.setText(header);
            overlayMessageLabel.setText(body);
            customOverlay.setVisible(true);
            customOverlay.setManaged(true);
        }
    }

    @FXML
    public void onCloseOverlayClick() {
        if (customOverlay != null) {
            customOverlay.setVisible(false);
            customOverlay.setManaged(false);
        }
        onDashboardClick();
    }

    private void showWarningAlert(String title, String header, String details) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title); alert.setHeaderText(header); alert.setContentText(details);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String header, String details) {
        Alert errorAlert = new Alert(Alert.AlertType.ERROR);
        errorAlert.setTitle(title); errorAlert.setHeaderText(header); errorAlert.setContentText(details);
        errorAlert.showAndWait();
    }

    // ==========================================
    // 🌐 NAVIGATION CONTROL ROUTINES
    // ==========================================
    @FXML public void onDashboardClick() { SceneManager.showDashboard(currentUser); }
    @FXML public void onMapClick() { SceneManager.showMap(currentUser); }
    @FXML public void onMyReportsClick() { SceneManager.showMyReports(); }
    @FXML public void onReportClick() { /* Current Scene */ }
    @FXML public void onProfileClick() { SceneManager.showProfile(); }
    @FXML public void onGalleryClick() { SceneManager.showGallery(currentUser); }
    @FXML public void onArchivedClick() { SceneManager.showArchivedRecords(); }
}

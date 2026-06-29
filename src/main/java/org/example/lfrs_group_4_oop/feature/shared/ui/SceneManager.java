package org.example.lfrs_group_4_oop.feature.shared.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.reporting.api.service.ReportService;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.lfrs_group_4_oop.feature.reporting.ui.DashboardController;
import org.example.lfrs_group_4_oop.feature.ai.ui.BotMatchesController;
import org.example.lfrs_group_4_oop.feature.items.ui.GalleryController;
import org.example.lfrs_group_4_oop.feature.items.ui.ItemDetailController;
import org.example.lfrs_group_4_oop.feature.identity.ui.LoginController;
import org.example.lfrs_group_4_oop.feature.items.ui.MapController;
import org.example.lfrs_group_4_oop.feature.items.ui.ReportController;
import org.example.lfrs_group_4_oop.feature.identity.ui.SignupController;
import org.example.lfrs_group_4_oop.feature.identity.ui.UserController;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.items.api.domain.MapZone;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserRepository;

import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

/**
 * Manages scene switching and dependency injection for the application.
 */
public class SceneManager {

    private static final Logger LOGGER = Logger.getLogger(SceneManager.class.getName());

    private SceneManager() {
        // Private constructor to hide the implicit public one
    }

    private static Stage primaryStage;
    private static User currentUser;

    private static final UserRepository userRepository = new org.example.lfrs_group_4_oop.feature.identity.api.persistence.UserDao();
    private static final ItemRepository itemRepository = new org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemDao();
    private static final CategoryRepository categoryRepository = new org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryDao();
    private static final UserModel userModel = new UserModel(userRepository);
    private static final ItemModel itemModel = new ItemModel(itemRepository, categoryRepository);
    private static final ReportService reportService = new ReportService(itemRepository);
    private static final ItemDataAggregator itemDataAggregator = new ItemDataAggregator(categoryRepository);

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
        if (user == null) {
            org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.clearSecurityContext();
        } else {
            org.example.lfrs_group_4_oop.feature.shared.api.util.HttpClientUtils.setCurrentRole(user.getRole());
        }
    }

    private static void switchScene(Parent root, String title) {
        if (primaryStage.getScene() == null) {
            primaryStage.setScene(new Scene(root));
        } else {
            primaryStage.getScene().setRoot(root);
        }

        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(200), root);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();

        primaryStage.setTitle(title);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void showLogin() {
        currentUser = null;
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/auth/Login.fxml"));
            Parent root = loader.load();
            
            LoginController controller = loader.getController();
            controller.setDependencies(userRepository);
            
            switchScene(root, "LFRS - Login");
        } catch (Exception e) {
            handleError("Login Load Error", e);
        }
    }

    public static void showSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/auth/Signup.fxml"));
            Parent root = loader.load();
            
            SignupController controller = loader.getController();
            controller.setDependencies(userModel);
            
            switchScene(root, "LFRS - Create Account");
        } catch (Exception e) {
            handleError("Signup Load Error", e);
        }
    }

    public static void showDashboard(User user) {
        if (user != null) {
            setCurrentUser(user);
        }
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/Dashboard.fxml"));
            Parent root = loader.load();
            
            DashboardController controller = loader.getController();
            controller.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, currentUser);
            
            switchScene(root, "LFRS - Dashboard");
        } catch (Exception e) {
            handleError("Dashboard Load Error", e);
        }
    }

    public static void showArchivedRecords() {
        if (currentUser == null || !UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole())) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(
                    "/org/example/lfrs_group_4_oop/fxml/archive/ArchivedRecords.fxml"));
            Parent root = loader.load();
            org.example.lfrs_group_4_oop.feature.items.ui.ArchivedRecordsController controller = loader.getController();
            controller.setDependencies(new org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemDao(), currentUser);
            switchScene(root, "LFRS - Archived Records");
        } catch (Exception e) {
            handleError("Archived Records Load Error", e);
        }
    }

    public static void showDashboard() {
        showDashboard(currentUser);
    }

    public static void showMyReports() {
        if (currentUser == null) return;
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/Dashboard.fxml"));
            Parent root = loader.load();
            
            DashboardController controller = loader.getController();
            controller.setDependencies(reportService, itemRepository, categoryRepository, itemDataAggregator, currentUser);
            controller.setMyReportsMode(true);
            
            switchScene(root, "LFRS - My Reports");
        } catch (Exception e) {
            handleError("My Reports Load Error", e);
        }
    }

    public static void showItemDetail(org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto item) {
        showItemDetails(item, currentUser);
    }

    public static void showItemDetails(ItemDisplayDto item, User user) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/item/ItemDetail.fxml"));
            Parent root = loader.load();
            
            ItemDetailController controller = loader.getController();
            controller.setDependencies(itemRepository, categoryRepository, user);
            controller.setItem(item);
            
            switchScene(root, "LFRS - Item Details");
        } catch (Exception e) {
            handleError("Item Detail Load Error", e);
        }
    }

    public static void showArchivedItemDetails(ArchivedItem archivedItem, User user) {
        if (user == null || !UserModel.ROLE_ADMIN.equalsIgnoreCase(user.getRole())) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(
                    "/org/example/lfrs_group_4_oop/fxml/item/ItemDetail.fxml"));
            Parent root = loader.load();

            ItemDetailController controller = loader.getController();
            controller.setArchivedItem(
                    org.example.lfrs_group_4_oop.feature.items.ui.ArchivedRecordsController.toDisplayDto(archivedItem),
                    user);

            switchScene(root, "LFRS - Archived Item Details");
        } catch (Exception e) {
            handleError("Archived Item Detail Load Error", e);
        }
    }

    public static void showReport() {
        try {
            LOGGER.info("SceneManager.showReport() called.");
            if (primaryStage == null) {
                throw new IllegalStateException("primaryStage is null");
            }

            java.net.URL fxmlUrl = SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/report/Report.fxml");
            LOGGER.log(java.util.logging.Level.INFO, () -> "Debug: FXML URL: " + fxmlUrl);
            
            if (fxmlUrl == null) {
                throw new IOException("Cannot find FXML resource: /org/example/lfrs_group_4_oop/fxml/report/Report.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();
            
            ReportController controller = loader.getController();
            if (controller == null) {
                throw new IllegalStateException("ReportController is null after loading FXML");
            }

            controller.setDependencies(itemModel, categoryRepository, currentUser);
            
            switchScene(root, "LFRS - Report Item");
            LOGGER.info("Report scene shown successfully.");
        } catch (Exception e) {
            handleError("Report Page Load Error", e);
        }
    }

    public static void showProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/user/Profile.fxml"));
            Parent root = loader.load();
            
            UserController controller = loader.getController();
            controller.setDependencies(userModel, currentUser);
            
            switchScene(root, "LFRS - User Profile");
        } catch (Exception e) {
            handleError("Profile Page Load Error", e);
        }
    }

    public static void showGallery(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/gallery/Gallery.fxml"));
            Parent root = loader.load();

            GalleryController controller = loader.getController();
            controller.setDependencies(itemModel, itemRepository, categoryRepository, user);

            switchScene(root, "LFRS - Photo Gallery");
        } catch (Exception e) {
            handleError("Gallery Page Load Error", e);
        }
    }

    public static void showGalleryWithFilteredList(User user, List<Item> preFilteredItems) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/gallery/Gallery.fxml"));
            Parent root = loader.load();

            GalleryController controller = loader.getController();
            controller.setDependencies(itemModel, itemRepository, categoryRepository, user);
            controller.displayCustomItemCollection(preFilteredItems);

            switchScene(root, "LFRS - AI Search Results");
        } catch (Exception e) {
            handleError("AI Gallery Route Error", e);
        }
    }

    public static void showGalleryWithZone(User user, MapZone zone, String floor) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/gallery/Gallery.fxml"));
            Parent root = loader.load();

            GalleryController controller = loader.getController();
            controller.setDependencies(itemModel, itemRepository, categoryRepository, user);
            controller.filterByZoneAndFloor(zone, floor);

            switchScene(root, "LFRS - Filtered Gallery");
        } catch (Exception e) {
            handleError("Gallery Transition Error", e);
        }
    }

    public static void showMap(User user) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/map/Map.fxml"));
            Parent root = loader.load();

            MapController controller = loader.getController();
            controller.setDependencies(itemModel, itemRepository, categoryRepository, user);

            switchScene(root, "LFRS - Campus Map");
        } catch (Exception e) {
            handleError("Map Load Error", e);
        }
    }

    public static void showBotMatches(List<Item> matches, User user) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/bot_matches.fxml"));
            Parent root = loader.load();

            BotMatchesController controller = loader.getController();
            controller.setResults(matches, user);

            switchScene(root, "LFRS - Dumbot Search Results");
        } catch (Exception e) {
            handleError("Dumbot View Load Error", e);
        }
    }

    public static void showBotMatchesWithPreloadedRoot(Parent root, List<Item> matches, User user, FXMLLoader loader) {
        try {
            BotMatchesController controller = loader.getController();
            controller.setResults(matches, user);

            if (primaryStage != null) {
                primaryStage.getScene().setRoot(root);
                primaryStage.setTitle("LFRS - Dumbot Search Results");
                primaryStage.toFront();
            } else {
                switchScene(root, "LFRS - Dumbot Search Results");
            }
        } catch (Exception e) {
            handleError("Dumbot View Load Error", e);
        }
    }

    private static void handleError(String title, Exception e) {
        LOGGER.log(java.util.logging.Level.SEVERE, e, () -> title + ": " + e.getMessage());

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("System Error");
        alert.setHeaderText(title);
        alert.setContentText(e.getMessage() != null ? e.getMessage() : e.toString());
        alert.showAndWait();
    }
}

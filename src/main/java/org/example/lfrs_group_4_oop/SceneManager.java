package org.example.lfrs_group_4_oop;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.example.lfrs_group_4_oop.controller.DashboardController;
import org.example.lfrs_group_4_oop.controller.LoginController;
import org.example.lfrs_group_4_oop.controller.ReportController;
import org.example.lfrs_group_4_oop.controller.SignupController;
import org.example.lfrs_group_4_oop.controller.UserController;
import org.example.lfrs_group_4_oop.dao.CategoryDao;
import org.example.lfrs_group_4_oop.dao.ItemDao;
import org.example.lfrs_group_4_oop.dao.UserDao;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.example.lfrs_group_4_oop.repository.UserRepository;
import org.example.lfrs_group_4_oop.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.service.ReportService;

import java.io.IOException;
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

    private static final UserRepository userRepository = new org.example.lfrs_group_4_oop.dao.UserDao();
    private static final ItemRepository itemRepository = new org.example.lfrs_group_4_oop.dao.ItemDao();
    private static final CategoryRepository categoryRepository = new org.example.lfrs_group_4_oop.dao.CategoryDao();
    private static final UserModel userModel = new UserModel(userRepository);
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
            currentUser = user;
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

    public static void showItemDetail(org.example.lfrs_group_4_oop.dto.ItemDisplayDto item) {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/item/ItemDetail.fxml"));
            Parent root = loader.load();
            
            org.example.lfrs_group_4_oop.controller.ItemDetailController controller = loader.getController();
            controller.setDependencies(itemRepository, currentUser);
            controller.setItem(item);
            
            switchScene(root, "LFRS - Item Details");
        } catch (Exception e) {
            handleError("Item Detail Load Error", e);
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

            ItemModel itemModel = new ItemModel(itemRepository, categoryRepository);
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

    private static void handleError(String title, Exception e) {
        LOGGER.log(java.util.logging.Level.SEVERE, e, () -> title + ": " + e.getMessage());

        Alert alert = new Alert(Alert.AlertType.ERROR);        alert.setTitle("System Error");
        alert.setHeaderText(title);
        alert.setContentText(e.getMessage() != null ? e.getMessage() : e.toString());
        alert.showAndWait();
    }
}
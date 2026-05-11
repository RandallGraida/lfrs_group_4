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

/**
 * Manages scene switching and dependency injection for the application.
 */
public class SceneManager {

    private static Stage primaryStage;
    private static User currentUser;
    private static final UserRepository userRepository = new UserDao();
    private static final ItemRepository itemRepository = new ItemDao();
    private static final CategoryRepository categoryRepository = new CategoryDao();
    private static final UserModel userModel = new UserModel(userRepository);
    private static final ReportService reportService = new ReportService(itemRepository);
    private static final ItemDataAggregator itemDataAggregator = new ItemDataAggregator(categoryRepository);

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void showLogin() {
        currentUser = null;
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/auth/Login.fxml"));
            Parent root = loader.load();
            
            LoginController controller = loader.getController();
            controller.setDependencies(userRepository);
            
            primaryStage.setScene(new Scene(root, 400, 300));
            primaryStage.setTitle("LFRS - Login");
            primaryStage.show();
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
            
            primaryStage.setScene(new Scene(root, 400, 500));
            primaryStage.setTitle("LFRS - Create Account");
            primaryStage.show();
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
            controller.setDependencies(reportService, itemRepository, itemDataAggregator, currentUser);
            
            primaryStage.setScene(new Scene(root, 800, 600));
            primaryStage.setTitle("LFRS - Dashboard");
            primaryStage.show();
        } catch (Exception e) {
            handleError("Dashboard Load Error", e);
        }
    }

    public static void showDashboard() {
        showDashboard(currentUser);
    }

    public static void showReport() {
        try {
            System.out.println("Debug: SceneManager.showReport() called.");
            if (primaryStage == null) {
                throw new IllegalStateException("primaryStage is null");
            }

            java.net.URL fxmlUrl = SceneManager.class.getResource("/org/example/lfrs_group_4_oop/fxml/report/Report.fxml");
            System.out.println("Debug: FXML URL: " + fxmlUrl);
            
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
            
            primaryStage.setScene(new Scene(root, 800, 600));
            primaryStage.setTitle("LFRS - Report Item");
            primaryStage.show();
            System.out.println("Debug: Report scene shown successfully.");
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
            
            primaryStage.setScene(new Scene(root, 800, 600));
            primaryStage.setTitle("LFRS - User Profile");
            primaryStage.show();
        } catch (Exception e) {
            handleError("Profile Page Load Error", e);
        }
    }

    private static void handleError(String title, Exception e) {
        System.err.println(title + ": " + e.getMessage());
        e.printStackTrace();
        
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("System Error");
        alert.setHeaderText(title);
        alert.setContentText(e.getMessage() != null ? e.getMessage() : e.toString());
        alert.showAndWait();
    }
}

package org.example.lfrs_group_4_oop;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.lfrs_group_4_oop.controller.LoginController;
import org.example.lfrs_group_4_oop.controller.SignupController;
import org.example.lfrs_group_4_oop.dao.UserDao;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.repository.UserRepository;

import java.io.IOException;

/**
 * Manages scene switching and dependency injection for the application.
 */
public class SceneManager {

    private static Stage primaryStage;
    private static final UserRepository userRepository = new UserDao();
    private static final UserModel userModel = new UserModel(userRepository);

    public static void setStage(Stage stage) {
        primaryStage = stage;
    }

    public static void showLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("fxml/auth/Login.fxml"));
            Parent root = loader.load();
            
            LoginController controller = loader.getController();
            controller.setDependencies(userRepository);
            
            primaryStage.setScene(new Scene(root, 400, 300));
            primaryStage.setTitle("LFRS - Login");
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void showSignup() {
        try {
            FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource("fxml/auth/Signup.fxml"));
            Parent root = loader.load();
            
            SignupController controller = loader.getController();
            controller.setDependencies(userModel);
            
            primaryStage.setScene(new Scene(root, 400, 400));
            primaryStage.setTitle("LFRS - Create Account");
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

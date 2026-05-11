package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.UserModel;

/**
 * Handles public user registration.
 * This controller allows new users to create an account by providing their name,
 * email, and password. It defaults the user's role to "Standard User".
 *
 */
public class SignupController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField studentNoField;

    @FXML
    private TextField programField;

    @FXML
    private TextField sectionField;

    @FXML
    private Label statusLabel;

    private UserModel userModel;

    /**
     * Injects the necessary business logic components.
     * 
     * @param userModel The domain model for user operations.
     */
    public void setDependencies(UserModel userModel) {
        this.userModel = userModel;
    }

    /**
     * Processes the signup request for a new user.
     * Gathers input, creates a User entity, and delegates registration to the UserModel.
     */
    @FXML
    protected void onSignupButtonClick() {
        try {
            User user = new User();
            user.setName(nameField.getText());
            user.setEmail(emailField.getText());
            user.setPassword(passwordField.getText());
            user.setStudentNo(studentNoField.getText());
            user.setProgram(programField.getText());
            user.setSection(sectionField.getText());
            // Role is defaulted to ROLE_USER in UserModel if null

            userModel.registerUser(user);
            statusLabel.setText("Account created! Please log in.");
        } catch (Exception e) {
            statusLabel.setText("Signup error: " + e.getMessage());
        }
    }

    /**
     * Navigates back to the login screen.
     */
    @FXML
    protected void onBackToLoginClick() {
        SceneManager.showLogin();
    }
}

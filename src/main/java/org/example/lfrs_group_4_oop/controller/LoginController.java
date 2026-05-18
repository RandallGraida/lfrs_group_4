package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.UserRepository;
import org.example.lfrs_group_4_oop.util.AnimationUtils;
import org.example.lfrs_group_4_oop.validator.UserValidator;
import org.example.lfrs_group_4_oop.exception.ValidationException;

public class LoginController {

    @FXML
    private javafx.scene.layout.HBox rootNode;
    @FXML
    private VBox leftPane;
    @FXML
    private VBox rightPane;

    @FXML
    private TextField emailField;
    @FXML
    private Label emailErrorLabel;

    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordVisibleField;
    @FXML
    private Button togglePasswordButton;
    @FXML
    private Label passwordErrorLabel;

    @FXML
    private Label statusLabel;
    
    @FXML
    private Button loginButton;

    private UserRepository userRepository;
    private boolean isPasswordVisible = false;

    public void setDependencies(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @FXML
    public void initialize() {
        if (leftPane != null) {
            AnimationUtils.applyFadeTransition(leftPane);
        }
        if (rightPane != null) {
            javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(javafx.util.Duration.millis(800), rightPane);
            ft.setFromValue(0.0);
            ft.setToValue(1.0);
            ft.setDelay(javafx.util.Duration.millis(200));
            ft.play();
        }
        if (loginButton != null) {
            AnimationUtils.makeTactile(loginButton);
        }

        // Bi-directional binding for password fields
        if (passwordField != null && passwordVisibleField != null) {
            passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        }

        // Inline validation listeners
        if (emailField != null) {
            emailField.textProperty().addListener((obs, oldV, newV) -> validateEmailInline(newV));
        }
        if (passwordField != null) {
            passwordField.textProperty().addListener((obs, oldV, newV) -> validatePasswordInline(newV));
        }
    }

    private void validateEmailInline(String email) {
        if (emailErrorLabel == null) return;
        try {
            UserValidator.validateEmail(email);
            clearError(emailErrorLabel, emailField);
        } catch (ValidationException e) {
            showError(emailErrorLabel, emailField, e.getMessage());
        }
    }

    private void validatePasswordInline(String password) {
        if (passwordErrorLabel == null) return;
        if (password == null || password.isEmpty()) {
            showError(passwordErrorLabel, passwordField, "Password cannot be empty.");
            if (passwordVisibleField != null) passwordVisibleField.setStyle("-fx-border-color: #EF4444;");
        } else {
            clearError(passwordErrorLabel, passwordField);
            if (passwordVisibleField != null) passwordVisibleField.setStyle("");
        }
    }

    private void showError(Label label, TextField field, String message) {
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
        if (field != null) {
            field.setStyle("-fx-border-color: #EF4444;");
        }
    }

    private void clearError(Label label, TextField field) {
        label.setVisible(false);
        label.setManaged(false);
        if (field != null) {
            field.setStyle("");
        }
    }

    @FXML
    protected void onTogglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            togglePasswordButton.setText("Hide");
        } else {
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            togglePasswordButton.setText("Show");
        }
    }

    @FXML
    protected void onLoginButtonClick() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email == null || email.isEmpty()) {
            showError(statusLabel, null, "Please enter an email.");
            return;
        }

        if (password == null || password.isEmpty()) {
            showError(statusLabel, null, "Please enter a password.");
            return;
        }

        try {
            User user = userRepository.findByEmail(email);
            if (user != null) {
                if (user.getPassword().equals(password)) {
                    clearError(statusLabel, null);
                    statusLabel.setText("Login successful! Welcome, " + user.getName());
                    SceneManager.showDashboard(user);
                } else {
                    showError(statusLabel, null, "Invalid password.");
                }
            } else {
                showError(statusLabel, null, "User not found.");
            }
        } catch (Exception e) {
            showError(statusLabel, null, "Login error: " + e.getMessage());
        }
    }

    @FXML
    protected void onGoToSignup() {
        SceneManager.showSignup();
    }
}

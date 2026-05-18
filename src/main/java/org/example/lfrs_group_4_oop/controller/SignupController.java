package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.util.AnimationUtils;
import org.example.lfrs_group_4_oop.validator.UserValidator;
import org.example.lfrs_group_4_oop.exception.ValidationException;

public class SignupController {

    @FXML
    private javafx.scene.layout.HBox rootNode;
    @FXML
    private VBox leftPane;
    @FXML
    private VBox rightPane;

    @FXML
    private TextField nameField;
    @FXML
    private Label nameErrorLabel;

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
    private TextField studentNoField;
    @FXML
    private Label studentNoErrorLabel;

    @FXML
    private TextField programField;

    @FXML
    private TextField sectionField;

    @FXML
    private Label statusLabel;

    @FXML
    private Button signupButton;

    private UserModel userModel;
    private boolean isPasswordVisible = false;

    public void setDependencies(UserModel userModel) {
        this.userModel = userModel;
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
        if (signupButton != null) {
            AnimationUtils.makeTactile(signupButton);
        }

        if (passwordField != null && passwordVisibleField != null) {
            passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        }

        if (nameField != null) {
            nameField.textProperty().addListener((obs, oldV, newV) -> validateNameInline(newV));
        }
        if (emailField != null) {
            emailField.textProperty().addListener((obs, oldV, newV) -> validateEmailInline(newV));
        }
        if (passwordField != null) {
            passwordField.textProperty().addListener((obs, oldV, newV) -> validatePasswordInline(newV));
        }
        if (studentNoField != null) {
            studentNoField.textProperty().addListener((obs, oldV, newV) -> validateStudentNoInline(newV));
        }
    }

    private void validateNameInline(String name) {
        if (nameErrorLabel == null) return;
        if (name == null || name.trim().isEmpty()) {
            showError(nameErrorLabel, nameField, "Name cannot be empty.");
        } else {
            clearError(nameErrorLabel, nameField);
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
        try {
            UserValidator.validatePasswordStrength(password);
            clearError(passwordErrorLabel, passwordField);
            if (passwordVisibleField != null) passwordVisibleField.setStyle("");
        } catch (ValidationException e) {
            showError(passwordErrorLabel, passwordField, e.getMessage());
            if (passwordVisibleField != null) passwordVisibleField.setStyle("-fx-border-color: #EF4444;");
        }
    }

    private void validateStudentNoInline(String studentNo) {
        if (studentNoErrorLabel == null) return;
        if (studentNo == null || studentNo.trim().isEmpty()) {
            showError(studentNoErrorLabel, studentNoField, "Student number is required.");
        } else {
            clearError(studentNoErrorLabel, studentNoField);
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
    protected void onSignupButtonClick() {
        // Trigger all validations
        validateNameInline(nameField.getText());
        validateEmailInline(emailField.getText());
        validatePasswordInline(passwordField.getText());
        validateStudentNoInline(studentNoField.getText());

        if (nameErrorLabel.isVisible() || emailErrorLabel.isVisible() || 
            passwordErrorLabel.isVisible() || studentNoErrorLabel.isVisible()) {
            showError(statusLabel, null, "Please fix the errors above.");
            return;
        }

        try {
            User user = new User();
            user.setName(nameField.getText());
            user.setEmail(emailField.getText());
            user.setPassword(passwordField.getText());
            user.setStudentNo(studentNoField.getText());
            user.setProgram(programField.getText());
            user.setSection(sectionField.getText());

            userModel.registerUser(user);
            
            clearError(statusLabel, null);
            statusLabel.setText("Account created! Please log in.");
            statusLabel.setStyle("-fx-text-fill: -fx-status-found;"); // Green success message
            statusLabel.setVisible(true);
            statusLabel.setManaged(true);
        } catch (Exception e) {
            showError(statusLabel, null, "Signup error: " + e.getMessage());
        }
    }

    @FXML
    protected void onBackToLoginClick() {
        SceneManager.showLogin();
    }
}

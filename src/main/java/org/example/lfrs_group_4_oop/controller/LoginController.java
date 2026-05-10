package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.UserRepository;

/**
 * Handles user authentication and initial application access.
 * This controller serves as the entry point for the Lost and Found Reporting System (LFRS).
 * It interacts with {@link org.example.lfrs_group_4_oop.model.UserModel} to verify credentials
 * and provide feedback on authentication status.
 */
public class LoginController {

    /** Input field for the user's registered email address. */
    @FXML
    private TextField emailField;

    /** Input field for the user's registered password. */
    @FXML
    private PasswordField passwordField;

    /** Label used to display success, error, or informational messages to the user. */
    @FXML
    private Label statusLabel;

    private UserRepository userRepository;

    /**
     * Injects the necessary data access components.
     * 
     * @param userRepository The data access repository for user entities.
     */
    public void setDependencies(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Attempts to authenticate the user based on the provided email and password.
     * Performs basic client-side validation for empty inputs before delegating
     * the search to the repository. Updates the {@code statusLabel} with the result.
     */
    @FXML
    protected void onLoginButtonClick() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email == null || email.isEmpty()) {
            statusLabel.setText("Please enter an email.");
            return;
        }

        if (password == null || password.isEmpty()) {
            statusLabel.setText("Please enter a password.");
            return;
        }

        try {
            User user = userRepository.findByEmail(email);
            if (user != null) {
                if (user.getPassword().equals(password)) {
                    statusLabel.setText("Login successful! Welcome, " + user.getName());
                    // TODO: Implementation of navigation to the main application view.
                } else {
                    statusLabel.setText("Invalid password.");
                }
            } else {
                statusLabel.setText("User not found.");
            }
        } catch (Exception e) {
            statusLabel.setText("Login error: " + e.getMessage());
        }
    }

    /**
     * Navigates to the user registration screen.
     */
    @FXML
    protected void onGoToSignup() {
        SceneManager.showSignup();
    }
}

package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.UserRepository;

/**
 * Handles user authentication and initial application access.
 * This controller serves as the entry point for the Lost and Found Reporting System (LFRS).
 * It interacts with {@link org.example.lfrs_group_4_oop.model.UserModel} to verify credentials
 * and provide feedback on authentication status.
 */
public class LoginController {

    @FXML
    private TextField emailField;

    /** Label used to display success, error, or informational messages to the user. */
    @FXML
    private Label statusLabel;

    private UserModel userModel;
    private UserRepository userRepository;

    /**
     * @param userModel The domain model for user operations.
     * @param userRepository The data access repository for user entities.
     */
    public void setDependencies(UserModel userModel, UserRepository userRepository) {
        this.userModel = userModel;
        this.userRepository = userRepository;
    }

    /**
     * Attempts to authenticate the user based on the provided email.
     * Performs basic client-side validation for empty inputs before delegating
     * the search to the repository. Updates the {@code statusLabel} with the result.
     */
    @FXML
    protected void onLoginButtonClick() {
        String email = emailField.getText();
        if (email == null || email.isEmpty()) {
            statusLabel.setText("Please enter an email.");
            return;
        }

        try {
            User user = userRepository.findByEmail(email);
            if (user != null) {
                statusLabel.setText("Login successful! Welcome, " + user.getName());
                // TODO: Implementation of navigation to the main application view.
            } else {
                statusLabel.setText("User not found.");
            }
        } catch (Exception e) {
            statusLabel.setText("Login error: " + e.getMessage());
        }
    }
}

package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.repository.UserRepository;

/**
 * Orchestrates user account management and administrative role assignment.
 * <p>
 * This controller facilitates the registration of system users and the configuration
 * of their access levels. It enforces business constraints by communicating with
 * {@link org.example.lfrs_group_4_oop.model.UserModel}.
 * </p>
 */
public class UserController {

    @FXML
    private TextField nameField;

    @FXML
    private TextField emailField;

    /** Selection for the user's system role (e.g., Administrator, Standard User). */
    @FXML
    private ComboBox<String> roleComboBox;

    /** Feedback label for registration status messages. */
    @FXML
    private Label statusLabel;

    private UserModel userModel;
    private UserRepository userRepository;

    /**
     * @param userModel The domain model for user-related business logic.
     * @param userRepository The data repository for user information.
     */
    public void setDependencies(UserModel userModel, UserRepository userRepository) {
        this.userModel = userModel;
        this.userRepository = userRepository;
    }

    /**
     * Prepares the UI controls for interaction.
     * Populates the role selection dropdown with valid system roles.
     */
    @FXML
    public void initialize() {
        if (roleComboBox != null) {
            roleComboBox.getItems().addAll(UserModel.ROLE_ADMIN, UserModel.ROLE_USER);
        }
    }

    /**
     * Processes the registration of a new system user.
     * Gathers inputs and captures and displays any validation errors to the user.
     */
    @FXML
    protected void onRegisterUserClick() {
        try {
            User user = new User();
            user.setName(nameField.getText());
            user.setEmail(emailField.getText());
            user.setRole(roleComboBox.getValue());

            userModel.registerUser(user);
            statusLabel.setText("User registered successfully.");
        } catch (Exception e) {
            statusLabel.setText("Registration error: " + e.getMessage());
        }
    }
}

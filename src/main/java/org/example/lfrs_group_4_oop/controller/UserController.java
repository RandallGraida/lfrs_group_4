package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.lfrs_group_4_oop.model.UserModel;

/**
 * Orchestrates administrative user account management and role assignment.
 * <p>
 * This controller facilitates the management of system users, including role configuration
 * and administrative updates.
 * </p>
 */
public class UserController {

    /** Selection for the user's system role (e.g., Administrator, Standard User). */
    @FXML
    private ComboBox<String> roleComboBox;

    /** Feedback label for administrative status messages. */
    @FXML
    private Label statusLabel;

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
}

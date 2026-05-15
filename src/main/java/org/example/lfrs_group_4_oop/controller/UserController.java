package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.lfrs_group_4_oop.model.UserModel;

import javafx.scene.paint.Color;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.exception.ValidationException;

/**
 * Orchestrates user account management and profile updates.
 */
public class UserController {

    @FXML
    private TextField nameField;
    @FXML
    private TextField studentNoField;
    @FXML
    private TextField programField;
    @FXML
    private TextField sectionField;
    @FXML
    private TextField emailField;

    /** Selection for the user's system role (e.g., Administrator, Standard User). */
    @FXML
    private ComboBox<String> roleComboBox;

    /** Feedback label for status messages. */
    @FXML
    private Label statusLabel;

    private UserModel userModel;
    private User currentUser;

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

    public void setDependencies(UserModel userModel, User currentUser) {
        this.userModel = userModel;
        this.currentUser = currentUser;
        populateFields();
    }

    private void populateFields() {
        if (currentUser != null) {
            if (nameField != null) nameField.setText(currentUser.getName());
            if (studentNoField != null) studentNoField.setText(currentUser.getStudentNo());
            if (programField != null) programField.setText(currentUser.getProgram());
            if (sectionField != null) sectionField.setText(currentUser.getSection());
            if (emailField != null) emailField.setText(currentUser.getEmail());
        }
    }

    @FXML
    public void onSaveClick() {
        try {
            currentUser.setName(nameField.getText());
            currentUser.setStudentNo(studentNoField.getText());
            currentUser.setProgram(programField.getText());
            currentUser.setSection(sectionField.getText());
            currentUser.setEmail(emailField.getText());

            userModel.updateProfile(currentUser);
            
            // Per instruction: "do not implement the session management" update here.
            // We skip SceneManager.setCurrentUser(currentUser);
            showStatus("Profile updated successfully! (Database only)", false);
        } catch (ValidationException e) {
            showStatus(e.getMessage(), true);
        } catch (Exception e) {
            showStatus("An unexpected error occurred: " + e.getMessage(), true);
        }
    }

    @FXML
    private void onDashboardClick() {
        SceneManager.showDashboard();
    }

    @FXML
    private void onMyReportsClick() {
        SceneManager.showMyReports();
    }

    @FXML
    private void onReportClick() {
        SceneManager.showReport();
    }

    @FXML
    private void onProfileClick() {
        SceneManager.showProfile();
    }

    private void showStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? Color.RED : Color.GREEN);
    }
}

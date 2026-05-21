package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import org.example.lfrs_group_4_oop.util.AnimationUtils;
import org.example.lfrs_group_4_oop.model.UserModel;

import javafx.scene.paint.Color;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.exception.ValidationException;

import java.io.File;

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
    @FXML
    private Label roleLabel;
    @FXML
    private Label userNameHeader;
    @FXML
    private ImageView avatarImageView;
    @FXML
    private ImageView headerAvatar;
    @FXML
    private StackPane navAvatarContainer;
    @FXML
    private Button navDashboard;
    @FXML
    private Button navMyReports;
    @FXML
    private Button navReport;
    @FXML
    private Button editProfileButton;
    @FXML
    private HBox editActionsBox;

    // Security Tab Fields
    @FXML
    private PasswordField currentPasswordField;
    @FXML
    private PasswordField newPasswordField;
    @FXML
    private PasswordField confirmPasswordField;
    @FXML
    private Label passwordStrengthLabel;

    /** Feedback label for status messages. */
    @FXML
    private Label statusLabel;

    private UserModel userModel;
    private User currentUser;

    @FXML
    public void initialize() {
        if (newPasswordField != null && passwordStrengthLabel != null) {
            newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
                updatePasswordStrength(newVal);
            });
        }
    }

    public void setDependencies(UserModel userModel, User currentUser) {
        this.userModel = userModel;
        this.currentUser = currentUser;
        populateFields();
        setEditMode(false);
        if (navAvatarContainer != null) {
            navAvatarContainer.getStyleClass().add("active");
        }
        if (editProfileButton != null) {
            AnimationUtils.makeTactile(editProfileButton);
        }
    }

    private void populateFields() {
        if (currentUser != null) {
            if (nameField != null) nameField.setText(currentUser.getName());
            if (studentNoField != null) studentNoField.setText(currentUser.getStudentNo());
            if (programField != null) programField.setText(currentUser.getProgram());
            if (sectionField != null) sectionField.setText(currentUser.getSection());
            if (emailField != null) emailField.setText(currentUser.getEmail());
            
            if (roleLabel != null) roleLabel.setText(currentUser.getRole());
            if (userNameHeader != null) userNameHeader.setText(currentUser.getName());
            
            loadAvatar();
        }
    }

    private void loadAvatar() {
        if (avatarImageView != null) {
            Image image = null;
            if (currentUser.getAvatarPath() != null && !currentUser.getAvatarPath().isEmpty()) {
                File file = new File(currentUser.getAvatarPath());
                if (file.exists()) {
                    image = new Image(file.toURI().toString());
                }
            }
            
            if (image == null) {
                java.io.InputStream resource = getClass().getResourceAsStream("/org/example/lfrs_group_4_oop/images/placeholder-avatar.png");
                if (resource != null) {
                    image = new Image(resource);
                }
            }

            avatarImageView.setImage(image);
            if (headerAvatar != null) {
                headerAvatar.setImage(image);
            }
        }
    }

    private void setEditMode(boolean isEditing) {
        if (nameField != null) nameField.setEditable(isEditing);
        if (studentNoField != null) studentNoField.setEditable(isEditing);
        if (programField != null) programField.setEditable(isEditing);
        if (sectionField != null) sectionField.setEditable(isEditing);
        if (emailField != null) emailField.setEditable(isEditing);

        if (editProfileButton != null) {
            editProfileButton.setVisible(!isEditing);
            editProfileButton.setManaged(!isEditing);
        }
        if (editActionsBox != null) {
            editActionsBox.setVisible(isEditing);
            editActionsBox.setManaged(isEditing);
        }
    }

    @FXML
    public void onEditClick() {
        setEditMode(true);
    }

    @FXML
    public void onCancelClick() {
        populateFields();
        setEditMode(false);
        showStatus("", false);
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
            
            setEditMode(false);
            userNameHeader.setText(currentUser.getName());
            showStatus("Profile updated successfully!", false);
            AnimationUtils.applyFadeTransition(userNameHeader);
        } catch (ValidationException e) {
            showStatus(e.getMessage(), true);
            AnimationUtils.shake(statusLabel);
        } catch (Exception e) {
            showStatus("An unexpected error occurred: " + e.getMessage(), true);
        }
    }

    @FXML
    public void onAvatarClick(javafx.scene.input.MouseEvent event) {
        ContextMenu contextMenu = new ContextMenu();
        
        MenuItem uploadItem = new MenuItem("Upload Picture");
        uploadItem.setOnAction(_ -> handleUploadPicture());
        
        MenuItem deleteItem = new MenuItem("Delete Picture");
        deleteItem.setOnAction(_ -> handleDeletePicture());
        
        contextMenu.getItems().addAll(uploadItem, deleteItem);
        contextMenu.show(avatarImageView, event.getScreenX(), event.getScreenY());
    }

    private void handleUploadPicture() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Picture");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        
        File selectedFile = fileChooser.showOpenDialog(avatarImageView.getScene().getWindow());
        if (selectedFile != null) {
            try {
                currentUser.setAvatarPath(selectedFile.getAbsolutePath());
                userModel.updateProfile(currentUser);
                loadAvatar();
                showStatus("Avatar updated successfully!", false);
                AnimationUtils.applyFadeTransition(avatarImageView);
            } catch (Exception e) {
                showStatus("Error updating avatar: " + e.getMessage(), true);
            }
        }
    }

    private void handleDeletePicture() {
        try {
            currentUser.setAvatarPath(null);
            userModel.updateProfile(currentUser);
            loadAvatar();
            showStatus("Avatar deleted.", false);
        } catch (Exception e) {
            showStatus("Error deleting avatar: " + e.getMessage(), true);
        }
    }

    @FXML
    public void onUpdatePasswordClick() {
        try {
            userModel.updatePassword(
                currentUser,
                currentPasswordField.getText(),
                newPasswordField.getText(),
                confirmPasswordField.getText()
            );
            
            currentPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            passwordStrengthLabel.setVisible(false);
            passwordStrengthLabel.setManaged(false);
            
            showStatus("Password updated successfully!", false);
        } catch (ValidationException e) {
            showStatus(e.getMessage(), true);
            AnimationUtils.shake(statusLabel);
        } catch (Exception e) {
            showStatus("Password update error: " + e.getMessage(), true);
        }
    }

    private void updatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            passwordStrengthLabel.setVisible(false);
            passwordStrengthLabel.setManaged(false);
            return;
        }

        passwordStrengthLabel.setVisible(true);
        passwordStrengthLabel.setManaged(true);
        passwordStrengthLabel.getStyleClass().removeAll("strength-weak", "strength-fair", "strength-strong");

        if (password.length() < 6) {
            passwordStrengthLabel.setText("Strength: Weak");
            passwordStrengthLabel.getStyleClass().add("strength-weak");
        } else if (password.length() < 10) {
            passwordStrengthLabel.setText("Strength: Fair");
            passwordStrengthLabel.getStyleClass().add("strength-fair");
        } else {
            passwordStrengthLabel.setText("Strength: Strong");
            passwordStrengthLabel.getStyleClass().add("strength-strong");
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
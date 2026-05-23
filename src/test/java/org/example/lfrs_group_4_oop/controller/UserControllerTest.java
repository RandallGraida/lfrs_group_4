package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class UserControllerTest {

    @Mock
    private UserModel userModel;

    @InjectMocks
    private UserController userController;

    private User testUser;
    private TextField nameField;
    private TextField studentNoField;
    private TextField programField;
    private TextField sectionField;
    private TextField emailField;
    private Label roleLabel;
    private Label userNameHeader;
    private Label statusLabel;

    @BeforeAll
    public static void initJavaFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            // Already started
        }
    }

    @BeforeEach
    public void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        testUser = new User(1, "Test User", "test@example.com", "pass", "Standard User");
        
        // Initialize JavaFX components
        nameField = new TextField();
        studentNoField = new TextField();
        programField = new TextField();
        sectionField = new TextField();
        emailField = new TextField();
        roleLabel = new Label();
        userNameHeader = new Label();
        statusLabel = new Label();

        // Inject fields via reflection since they are @FXML private
        injectField("nameField", nameField);
        injectField("studentNoField", studentNoField);
        injectField("programField", programField);
        injectField("sectionField", sectionField);
        injectField("emailField", emailField);
        injectField("roleLabel", roleLabel);
        injectField("userNameHeader", userNameHeader);
        injectField("statusLabel", statusLabel);

        userController.setDependencies(userModel, testUser);
    }

    private void injectField(String fieldName, Object value) throws Exception {
        Field field = UserController.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(userController, value);
    }

    @Test
    public void testOnSaveClickSuccess() {
        nameField.setText("New Name");
        studentNoField.setText("2024-001");
        programField.setText("BSIT");
        sectionField.setText("IT4A");
        emailField.setText("new@example.com");

        userController.onSaveClick();

        verify(userModel).updateProfile(testUser);
        assertEquals("New Name", testUser.getName());
        assertEquals("2024-001", testUser.getStudentNo());
        assertEquals("Profile updated successfully!", statusLabel.getText());
    }

    @Test
    public void testOnSaveClickValidationError() {
        nameField.setText(""); // Should cause error
        doThrow(new ValidationException("Name cannot be empty.")).when(userModel).updateProfile(any());

        userController.onSaveClick();

        assertEquals("Name cannot be empty.", statusLabel.getText());
    }

    @Test
    public void testOnLogoutClick() {
        try (var mockedSceneManager = mockStatic(org.example.lfrs_group_4_oop.SceneManager.class)) {
            userController.onLogoutClick();
            mockedSceneManager.verify(org.example.lfrs_group_4_oop.SceneManager::showLogin);
        }
    }
}

package org.example.lfrs_group_4_oop.feature.identity.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SignupControllerTest {

    private SignupController signupController;

    @Mock
    private UserModel userModel;

    private TextField nameField;
    private TextField emailField;
    private PasswordField passwordField;
    private TextField studentNoField;
    private TextField programField;
    private TextField sectionField;
    private Label statusLabel;
    
    private Label nameErrorLabel;
    private Label emailErrorLabel;
    private Label passwordErrorLabel;
    private Label studentNoErrorLabel;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            // Toolkit already initialized
            latch.countDown();
        }
        latch.await();
    }

    @BeforeEach
    void setUp() throws Exception {
        signupController = new SignupController();
        signupController.setDependencies(userModel);

        nameField = new TextField();
        emailField = new TextField();
        passwordField = new PasswordField();
        studentNoField = new TextField();
        programField = new TextField();
        sectionField = new TextField();
        statusLabel = new Label();
        
        nameErrorLabel = new Label();
        emailErrorLabel = new Label();
        passwordErrorLabel = new Label();
        studentNoErrorLabel = new Label();

        // Use reflection to set private FXML fields
        setPrivateField(signupController, "nameField", nameField);
        setPrivateField(signupController, "emailField", emailField);
        setPrivateField(signupController, "passwordField", passwordField);
        setPrivateField(signupController, "studentNoField", studentNoField);
        setPrivateField(signupController, "programField", programField);
        setPrivateField(signupController, "sectionField", sectionField);
        setPrivateField(signupController, "statusLabel", statusLabel);
        
        setPrivateField(signupController, "nameErrorLabel", nameErrorLabel);
        setPrivateField(signupController, "emailErrorLabel", emailErrorLabel);
        setPrivateField(signupController, "passwordErrorLabel", passwordErrorLabel);
        setPrivateField(signupController, "studentNoErrorLabel", studentNoErrorLabel);
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testOnSignupButtonClick_Success() throws InterruptedException {
        // Arrange
        nameField.setText("John Doe");
        emailField.setText("john@example.com");
        passwordField.setText("securePassword123");
        studentNoField.setText("2023-00001");

        // Act
        signupController.onSignupButtonClick();

        // Assert
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userModel, timeout(3000)).registerUser(userCaptor.capture());
        
        // Wait for JavaFX thread to execute the success callback actions
        CountDownLatch latch = new CountDownLatch(1);
        Platform.runLater(latch::countDown);
        latch.await();

        User registeredUser = userCaptor.getValue();
        assertEquals("John Doe", registeredUser.getName());
        assertEquals("john@example.com", registeredUser.getEmail());
        assertEquals("securePassword123", registeredUser.getPassword());
        assertEquals("Account created! Please log in.", statusLabel.getText());
    }

    @Test
    void testOnSignupButtonClick_Failure() {
        // Arrange
        nameField.setText("John Doe");
        emailField.setText("invalid-email");
        studentNoField.setText("2023-00001");
        
        // Act
        signupController.onSignupButtonClick();

        // Assert
        assertEquals("Please fix the errors above.", statusLabel.getText());
    }
}

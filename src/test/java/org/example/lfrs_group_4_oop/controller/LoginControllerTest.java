package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.repository.UserRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

/**
 * Frontend Logic tests for LoginController.
 * Verifies that UI interactions correctly read input and update status labels.
 */
@ExtendWith(MockitoExtension.class)
public class LoginControllerTest {

    private LoginController loginController;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Stage mockStage;

    private TextField emailField;
    private PasswordField passwordField;
    private Label statusLabel;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }
        latch.await();
    }

    @BeforeEach
    void setUp() throws Exception {
        SceneManager.setStage(mockStage);
        loginController = new LoginController();
        loginController.setDependencies(userRepository);

        emailField = new TextField();
        passwordField = new PasswordField();
        statusLabel = new Label();

        setPrivateField(loginController, "emailField", emailField);
        setPrivateField(loginController, "passwordField", passwordField);
        setPrivateField(loginController, "statusLabel", statusLabel);
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testOnLoginButtonClick_Success() {
        // Arrange
        emailField.setText("test@example.com");
        passwordField.setText("password123");
        User mockUser = new User();
        mockUser.setName("Test User");
        mockUser.setPassword("password123");
        when(userRepository.findByEmail("test@example.com")).thenReturn(mockUser);

        // Act
        loginController.onLoginButtonClick();

        // Assert
        assertEquals("Login successful! Welcome, Test User", statusLabel.getText());
    }

    @Test
    void testOnLoginButtonClick_InvalidPassword() {
        // Arrange
        emailField.setText("test@example.com");
        passwordField.setText("wrongPassword");
        User mockUser = new User();
        mockUser.setName("Test User");
        mockUser.setPassword("password123");
        when(userRepository.findByEmail("test@example.com")).thenReturn(mockUser);

        // Act
        loginController.onLoginButtonClick();

        // Assert
        assertEquals("Invalid password.", statusLabel.getText());
    }

    @Test
    void testOnLoginButtonClick_UserNotFound() {
        // Arrange
        emailField.setText("nonexistent@example.com");
        passwordField.setText("anyPassword");
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(null);

        // Act
        loginController.onLoginButtonClick();

        // Assert
        assertEquals("User not found.", statusLabel.getText());
    }

    @Test
    void testOnLoginButtonClick_EmptyEmail() {
        // Arrange
        emailField.setText("");
        passwordField.setText("password123");

        // Act
        loginController.onLoginButtonClick();

        // Assert
        assertEquals("Please enter an email.", statusLabel.getText());
        verifyNoInteractions(userRepository);
    }

    @Test
    void testOnLoginButtonClick_EmptyPassword() {
        // Arrange
        emailField.setText("test@example.com");
        passwordField.setText("");

        // Act
        loginController.onLoginButtonClick();

        // Assert
        assertEquals("Please enter a password.", statusLabel.getText());
        verifyNoInteractions(userRepository);
    }
}

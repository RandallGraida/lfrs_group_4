package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MockitoExtension.class)
public class UserControllerTest {

    private UserController userController;

    private ComboBox<String> roleComboBox;
    private Label statusLabel;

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
        userController = new UserController();

        roleComboBox = new ComboBox<>();
        statusLabel = new Label();

        setPrivateField(userController, "roleComboBox", roleComboBox);
        setPrivateField(userController, "statusLabel", statusLabel);
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void testInitialize() {
        // Act
        userController.initialize();

        // Assert
        assertTrue(roleComboBox.getItems().contains(UserModel.ROLE_ADMIN));
        assertTrue(roleComboBox.getItems().contains(UserModel.ROLE_USER));
    }
}

package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    private ReportController reportController;

    @Mock
    private ItemModel itemModel;

    @Mock
    private CategoryRepository categoryRepository;

    private TextField titleField;
    private TextArea descriptionField;
    private ComboBox<Category> categoryComboBox;
    private TextField locationField;
    private Label statusLabel;
    private Label imagePathLabel;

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
        reportController = new ReportController();

        titleField = new TextField();
        descriptionField = new TextArea();
        categoryComboBox = new ComboBox<>();
        locationField = new TextField();
        statusLabel = new Label();
        imagePathLabel = new Label();

        setPrivateField(reportController, "titleField", titleField);
        setPrivateField(reportController, "descriptionField", descriptionField);
        setPrivateField(reportController, "categoryComboBox", categoryComboBox);
        setPrivateField(reportController, "locationField", locationField);
        setPrivateField(reportController, "statusLabel", statusLabel);
        setPrivateField(reportController, "imagePathLabel", imagePathLabel);
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    @Test
    void onSubmitClick_ValidForm_RegistersItemAndClearsForm() {
        // Arrange
        User user = new User();
        user.setId(1);
        Category category = new Category(1, "Electronics");
        
        when(categoryRepository.findAll()).thenReturn(List.of(category));
        reportController.setDependencies(itemModel, categoryRepository, user);

        titleField.setText("Found Phone");
        descriptionField.setText("iPhone 13 near library");
        locationField.setText("Library");
        categoryComboBox.setValue(category);

        // Act
        reportController.onSubmitClick();

        // Assert
        verify(itemModel).registerItem(any(Item.class));
        assertEquals("Item reported successfully!", statusLabel.getText());
        assertTrue(titleField.getText().isEmpty());
        assertTrue(descriptionField.getText().isEmpty());
        assertTrue(locationField.getText().isEmpty());
    }

    @Test
    void onSubmitClick_ModelThrowsException_DisplaysErrorMessage() {
        // Arrange
        doThrow(new RuntimeException("Database error")).when(itemModel).registerItem(any(Item.class));
        
        when(categoryRepository.findAll()).thenReturn(List.of());
        reportController.setDependencies(itemModel, categoryRepository, new User());

        // Act
        reportController.onSubmitClick();

        // Assert
        assertTrue(statusLabel.getText().contains("Error: Database error"));
        assertEquals("red", statusLabel.getStyle().contains("red") ? "red" : "");
    }

    @Test
    void setDependencies_PopulatesCategories() {
        // Arrange
        Category cat1 = new Category(1, "Electronics");
        Category cat2 = new Category(2, "Books");
        when(categoryRepository.findAll()).thenReturn(List.of(cat1, cat2));

        // Act
        reportController.setDependencies(itemModel, categoryRepository, new User());

        // Assert
        assertEquals(2, categoryComboBox.getItems().size());
        assertEquals(cat1, categoryComboBox.getValue());
    }
}

package org.example.lfrs_group_4_oop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

public class ReportController {

    @FXML
    private ComboBox<String> statusComboBox;

    @FXML
    private TextField titleField;

    @FXML
    private TextField descriptionField;

    @FXML
    private ComboBox<Category> categoryComboBox;

    @FXML
    private TextField locationField;

    @FXML
    private Label imagePathLabel;

    @FXML
    private Label statusLabel;

    private ItemModel itemModel;
    private CategoryRepository categoryRepository;
    private User currentUser;
    private String selectedImagePath;

    public void setDependencies(ItemModel itemModel, CategoryRepository categoryRepository, User currentUser) {
        this.itemModel = itemModel;
        this.categoryRepository = categoryRepository;
        this.currentUser = currentUser;

        initializeForm();
    }

    private void initializeForm() {
        statusComboBox.setItems(FXCollections.observableArrayList(ItemModel.STATUS_LOST, ItemModel.STATUS_FOUND));
        statusComboBox.setValue(ItemModel.STATUS_LOST);

        categoryComboBox.setConverter(new javafx.util.StringConverter<Category>() {
            @Override
            public String toString(Category category) {
                return category == null ? "" : category.getCategoryName();
            }

            @Override
            public Category fromString(String string) {
                return null; // Not needed for a non-editable ComboBox
            }
        });

        List<Category> categories = categoryRepository.findAll();
        categoryComboBox.setItems(FXCollections.observableArrayList(categories));
        if (!categories.isEmpty()) {
            categoryComboBox.setValue(categories.get(0));
        }
    }

    @FXML
    public void onSelectImageClick() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Item Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            selectedImagePath = selectedFile.getAbsolutePath();
            imagePathLabel.setText(selectedFile.getName());
        }
    }

    @FXML
    public void onSubmitClick() {
        try {
            Item item = new Item();
            item.setTitle(titleField.getText());
            item.setDescription(descriptionField.getText());
            item.setStatus(statusComboBox.getValue());
            item.setLocation(locationField.getText());
            item.setImagePath(selectedImagePath);
            item.setDateReported(LocalDateTime.now());
            
            Category selectedCategory = categoryComboBox.getValue();
            if (selectedCategory != null) {
                item.setCategoryId(selectedCategory.getId());
            }

            if (currentUser != null) {
                item.setReporterId(currentUser.getId());
            }

            itemModel.registerItem(item);
            statusLabel.setText("Item reported successfully!");
            statusLabel.setStyle("-fx-text-fill: green;");
            
            // Clear form
            titleField.clear();
            descriptionField.clear();
            locationField.clear();
            selectedImagePath = null;
            imagePathLabel.setText("No file selected");

        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    @FXML
    public void onDashboardClick() {
        SceneManager.showDashboard(currentUser);
    }

    @FXML
    public void onReportClick() {
        // Already on report page, do nothing or refresh
    }

    @FXML
    public void onProfileClick() {
        SceneManager.showProfile();
    }
}

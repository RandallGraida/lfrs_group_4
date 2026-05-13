package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;

import java.io.File;

public class ItemDetailController {

    @FXML
    private Label titleLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label categoryLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private ImageView imageView;

    @FXML
    private HBox imageContainer;

    private ItemDisplayDto currentItem;

    public void setItem(ItemDisplayDto item) {
        this.currentItem = item;
        if (item != null) {
            titleLabel.setText(item.getTitle());
            descriptionLabel.setText(item.getDescription());
            categoryLabel.setText(item.getCategoryName());
            locationLabel.setText(item.getLocation());
            statusLabel.setText(item.getStatus());
            dateLabel.setText(item.getDisplayDate());

            if (item.getImagePath() != null && !item.getImagePath().isEmpty()) {
                File file = new File(item.getImagePath());
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString());
                    imageView.setImage(image);
                    imageContainer.setVisible(true);
                    imageContainer.setManaged(true);
                } else {
                    imageContainer.setVisible(false);
                    imageContainer.setManaged(false);
                }
            } else {
                imageContainer.setVisible(false);
                imageContainer.setManaged(false);
            }
        }
    }

    @FXML
    public void onBackClick() {
        SceneManager.showDashboard();
    }
}

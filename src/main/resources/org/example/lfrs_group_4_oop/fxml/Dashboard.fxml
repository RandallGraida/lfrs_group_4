package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;
import org.example.lfrs_group_4_oop.SceneManager;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;

import java.io.File;
import java.util.List;

public class GalleryController {

    @FXML private TilePane galleryTilePane;
    @FXML private Button navDashboard;
    @FXML private Button navMyReports;
    @FXML private Button navReport;
    @FXML private Button navGallery;
    @FXML private ImageView headerAvatar;
    @FXML private StackPane navAvatarContainer;

    private ItemModel itemModel;
    private ItemRepository itemRepository;
    private User currentUser;

    public void setDependencies(ItemModel itemModel, ItemRepository itemRepository, User currentUser) {
        this.itemModel = itemModel;
        this.itemRepository = itemRepository;
        this.currentUser = currentUser;

        // Dynamically load user avatar into header bar if present
        org.example.lfrs_group_4_oop.util.ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);

        loadGalleryCards();
    }

    private void loadGalleryCards() {
        galleryTilePane.getChildren().clear();

        if (itemRepository == null) return;

        List<Item> rawItems = itemRepository.findAll();

        if (rawItems == null || rawItems.isEmpty()) {
            Label noItemsLabel = new Label("No reported items found.");
            noItemsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B; -fx-font-style: italic;");
            galleryTilePane.getChildren().add(noItemsLabel);
            return;
        }

        for (Item item : rawItems) {
            if (item.getImagePath() == null || item.getImagePath().trim().isEmpty()) {
                continue;
            }

            File imgFile = new File(item.getImagePath());
            if (!imgFile.exists()) {
                continue;
            }

            ItemDisplayDto dto = new ItemDisplayDto.Builder()
                    .id(item.getId())
                    .title(item.getTitle() != null ? item.getTitle() : "Untitled Item")
                    .description(item.getDescription())
                    .location(item.getLocation())
                    .status(item.getStatus())
                    .imagePath(item.getImagePath())
                    .rawDate(item.getDateReported())
                    .categoryName("Reported Item")
                    .reporterName("Unknown User")
                    .build();

            // Card Base: Perfectly matched dimensions and crisp dropdown drop shadow lines
            VBox card = new VBox();
            card.setSpacing(12);
            card.setPadding(new Insets(0, 0, 12, 0)); // Padding bottom only, allowing image to bleed to edges if desired
            card.setPrefWidth(230);
            card.setMinWidth(230);
            card.setMaxWidth(230);
            card.setPrefHeight(260);
            card.setMinHeight(260);
            card.setMaxHeight(260);
            card.setStyle("-fx-background-color: #FFFFFF; -fx-background-radius: 8px; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.06), 12, 0, 0, 4); -fx-cursor: hand; -fx-background-radius: 8px; -fx-border-radius: 8px; -fx-overflow: hidden;");

            // Fixed Image Sizing Container Window Viewport
            StackPane imgWrapper = new StackPane();
            imgWrapper.setPrefHeight(150);
            imgWrapper.setMaxHeight(150);
            imgWrapper.setMinHeight(150);
            imgWrapper.setStyle("-fx-background-color: #F1F5F9; -fx-background-radius: 8px 8px 0px 0px;"); // Subtle light-gray background placeholder if ratios mismatch

            ImageView imageView = new ImageView();
            imageView.setFitWidth(230);
            imageView.setFitHeight(150);
            imageView.setPreserveRatio(true);
            imageView.setImage(new Image(imgFile.toURI().toString()));

            StackPane.setAlignment(imageView, javafx.geometry.Pos.CENTER);
            imgWrapper.getChildren().add(imageView);

            // Text Label Elements Containers Wrapper
            VBox textContainer = new VBox();
            textContainer.setSpacing(4);
            textContainer.setPadding(new Insets(0, 12, 0, 12));

            Label titleLabel = new Label(dto.getTitle());
            titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 15px; -fx-text-fill: #1E293B;");
            titleLabel.setWrapText(false);

            Label descLabel = new Label(dto.getDescription());
            descLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            descLabel.setWrapText(true);
            descLabel.setPrefHeight(34);
            descLabel.setMaxHeight(34);

            textContainer.getChildren().addAll(titleLabel, descLabel);

            // Assemble Component Cards
            card.getChildren().addAll(imgWrapper, textContainer);

            card.setOnMouseClicked(event -> {
                SceneManager.showItemDetails(dto, currentUser);
            });

            galleryTilePane.getChildren().add(card);
        }
    }



    // --- Global Navigation Links ---
    @FXML public void onDashboardClick() { SceneManager.showDashboard(currentUser); }
    @FXML public void onMyReportsClick() { SceneManager.showMyReports(); }
    @FXML public void onReportClick() { SceneManager.showReport(); }
    @FXML public void onGalleryClick() { /* Do nothing - already here */ }
    @FXML public void onProfileClick() { SceneManager.showProfile(); }
}

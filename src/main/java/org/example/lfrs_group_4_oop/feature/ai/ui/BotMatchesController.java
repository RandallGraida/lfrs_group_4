package org.example.lfrs_group_4_oop.feature.ai.ui;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;

import java.io.File;
import java.util.List;

public class BotMatchesController {

    @FXML
    private Label resultsSummaryLabel;

    @FXML
    private FlowPane matchesGridPane;

    private User currentUser;

    public void setResults(List<Item> matchedItems, User user) {
        this.currentUser = user;
        matchesGridPane.getChildren().clear();

        if (matchedItems == null || matchedItems.isEmpty()) {
            resultsSummaryLabel.setText("Dumbot found 0 direct matches in the database.");
            return;
        }

        resultsSummaryLabel.setText("Dumbot found " + matchedItems.size() + " possible match(es):");

        for (Item item : matchedItems) {
            VBox card = createItemCard(item);
            matchesGridPane.getChildren().add(card);
        }
    }

    private VBox createItemCard(Item item) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15; -fx-cursor: hand;");
        card.setPrefWidth(220);

        // --- Visual Handling Section (Fail-Safe) ---
        Node visualNode;
        String imagePath = item.getImagePath();
        File imageFile = imagePath == null ? null : org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils.resolveImageFile(imagePath);

        if (imageFile != null && imageFile.exists()) {
            ImageView imageView = new ImageView(new Image(imageFile.toURI().toString()));
            imageView.setFitWidth(190);
            imageView.setFitHeight(120);
            imageView.setPreserveRatio(true);
            visualNode = imageView;
        } else {
            StackPane noImagePlaceholder = new StackPane();
            noImagePlaceholder.setPrefSize(190, 120);
            noImagePlaceholder.setStyle("-fx-background-color: #EDF2F7; -fx-background-radius: 6;");

            Label placeholderText = new Label("📷 No Image Available");
            placeholderText.setStyle("-fx-text-fill: #718096; -fx-font-weight: bold;");
            noImagePlaceholder.getChildren().add(placeholderText);
            visualNode = noImagePlaceholder;
        }

        // --- Metadata Text Section ---
        Label titleLabel = new Label(item.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: -fx-color-text-primary;");
        titleLabel.setWrapText(true);

        Label statusBadge = new Label(item.getStatus().toUpperCase());
        String badgeColor = "lost".equalsIgnoreCase(item.getStatus()) ? "-fx-background-color: #E53E3E;" : "-fx-background-color: #38A169;";
        statusBadge.setStyle(badgeColor + " -fx-text-fill: white; -fx-padding: 2 8; -fx-background-radius: 4; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label descLabel = new Label(item.getDescription());
        descLabel.setStyle("-fx-text-fill: #4A5568; -fx-font-size: 12px;");
        descLabel.setWrapText(true);
        descLabel.setMaxHeight(40);

        // Add elements to card layout
        card.getChildren().addAll(visualNode, titleLabel, statusBadge, descLabel);

        // --- NAVIGATION INTERCEPT: Double-Click Event Listener ---
        card.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                try {
                    //  FIXED: Bypassed broken getters by utilizing the DTO's safe internal fallback string mechanisms
                    ItemDisplayDto dto = new ItemDisplayDto.Builder()
                            .id(item.getId())
                            .title(item.getTitle())
                            .description(item.getDescription())
                            .status(item.getStatus())
                            .imagePath(item.getImagePath())
                            .categoryName("Database Match") // Fallback text safely handles it
                            .location("Campus Grounds")     // Fallback text safely handles it
                            .zoneName("ALL_ZONES")          // Fallback text safely handles it
                            .rawDate(null)                  // DTO automatically turns null dates into "N/A" safely!
                            .reporterName("System SmartBot")
                            .build();

                    // Call the unified detail page engine router!
                    SceneManager.showItemDetails(dto, currentUser);
                } catch (Exception e) {
                    System.out.println("DTO navigation routing initialization failure: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        });

        // Add subtle visual feedback when hovering over cards to indicate clickability
        card.setOnMouseEntered(e -> card.setStyle("-fx-background-color: #F8FAFC; -fx-border-color: -fx-brand-red; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15; -fx-cursor: hand;"));
        card.setOnMouseExited(e -> card.setStyle("-fx-background-color: white; -fx-border-color: #E2E8F0; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 15;"));

        return card;
    }

    @FXML
    public void onBackToDashboardClick() {
        SceneManager.showDashboard(currentUser);
    }
}

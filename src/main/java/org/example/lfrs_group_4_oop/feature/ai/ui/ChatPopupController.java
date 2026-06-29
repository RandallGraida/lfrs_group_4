package org.example.lfrs_group_4_oop.feature.ai.ui;
import org.example.lfrs_group_4_oop.feature.ai.api.service.LocalAiChatService;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage; // ADDED: Missing Stage import
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.ai.api.support.ChatAssistantEngine;

import java.util.List;

public class ChatPopupController {

    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessageVBox;
    @FXML private TextField chatInputField;


    private ItemRepository itemRepository;
    private User currentUser;
    private ChatAssistantEngine assistantEngine;
    private LocalAiChatService localAiChatService;
    private Label thinkingLabel;

    @FXML
    public void initialize() {
        // Instantiate our ultra-light 60MB bge-micro matching asset engine
        this.assistantEngine = new ChatAssistantEngine();

        // Post a friendly intro message right when the window opens
        appendChatBubble("Hello! Describe what you missing or dropped on campus, and I'll sift through database possibilities for you.", false);
    }

    public void setDependencies(ItemRepository itemRepository, User currentUser) {
        this.itemRepository = itemRepository;
        this.currentUser = currentUser;
        this.localAiChatService = new LocalAiChatService(itemRepository);
    }

    private void appendChatBubbleNode(Label label, boolean isUser) {
        HBox rowContainer = new HBox();
        rowContainer.setMaxWidth(Double.MAX_VALUE);

        // Style the label to match your existing bubble look
        label.setWrapText(true);
        label.setMaxWidth(220);

        if (isUser) {
            rowContainer.setAlignment(Pos.CENTER_RIGHT);
            label.setStyle("-fx-background-color: #DCF8C6; -fx-text-fill: #000000; -fx-background-radius: 12px; -fx-padding: 8px 12px;");
        } else {
            rowContainer.setAlignment(Pos.CENTER_LEFT);
            label.setStyle("-fx-background-color: #EAEAEA; -fx-text-fill: #000000; -fx-background-radius: 12px; -fx-padding: 8px 12px;");
        }

        rowContainer.getChildren().add(label);
        chatMessageVBox.getChildren().add(rowContainer);
        chatScrollPane.setVvalue(1.0);
    }

    @FXML
    private void onSendMessageClick() {
        String userInput = chatInputField.getText();
        if (userInput == null || userInput.trim().isEmpty()) return;

        // 1. Instantly print the user bubble on screen
        appendChatBubble(userInput, true);
        chatInputField.clear();

        // 2. Grab the local database items before spawning the background task
        List<Item> databaseCorpus = itemRepository.findAll();

        // Create the thinking label once
        thinkingLabel = new Label("🤖 [Dumbot]: Thinking...");
        appendChatBubbleNode(thinkingLabel, false); // Helper to add a specific node

        // 🚀 SPAWN A BACKGROUND WORKER THREAD: Prevents JavaFX from hanging!
        // 🚀 INSIDE YOUR BACKGROUND WORKER THREAD:
        new Thread(() -> {
            try {
                // A. Run the AI Binary Gate first
                boolean isLookingForItem = localAiChatService.isItemInquiry(userInput);

                // B. Run your sorting logic
                List<Item> possibilities = assistantEngine.searchDatabasePossibilities(userInput, databaseCorpus, 0.25);

                possibilities.sort((itemA, itemB) -> {
                    double scoreA = assistantEngine.calculateSemanticSimilarity(userInput, itemA.getTitle() + " " + itemA.getDescription());
                    double scoreB = assistantEngine.calculateSemanticSimilarity(userInput, itemB.getTitle() + " " + itemB.getDescription());
                    return Double.compare(scoreB, scoreA);
                });
                String aiResponseText = localAiChatService.chat(userInput);

                final String finalResponse = aiResponseText;
                final List<Item> finalMatches = possibilities;
                final boolean finalTriggerGrid = isLookingForItem; // Capture AI intent gate result

                Platform.runLater(() -> {
                    chatMessageVBox.getChildren().remove(thinkingLabel);
                    appendChatBubble(finalResponse, false);

                    // Grid opens ONLY if the database has options AND the AI determined it's an item inquiry!
                    if (finalTriggerGrid && !finalMatches.isEmpty()) {
                        SceneManager.showBotMatches(finalMatches, currentUser);
                    }
                });

            } catch (Exception e) {
                Platform.runLater(() -> {
                    chatMessageVBox.getChildren().remove(thinkingLabel);
                    appendChatBubble("The local assistant could not respond. Check that the local AI files are available in the bin folder.", false);
                });
            }
        }).start();
    }

    /**
     * Dynamically builds a chat bubble node with proper alignment and colors.
     */
    private void appendChatBubble(String text, boolean isUser) {
        HBox rowContainer = new HBox();
        rowContainer.setMaxWidth(Double.MAX_VALUE);

        Label messageLabel = new Label(text);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(220); // Prevent wide text stretching

        // Uniform layout styling variables matrix rules
        if (isUser) {
            rowContainer.setAlignment(Pos.CENTER_RIGHT);
            messageLabel.setStyle("-fx-background-color: #DCF8C6; -fx-text-fill: #000000; -fx-background-radius: 12px; -fx-padding: 8px 12px;");
        } else {
            rowContainer.setAlignment(Pos.CENTER_LEFT);
            messageLabel.setStyle("-fx-background-color: #EAEAEA; -fx-text-fill: #000000; -fx-background-radius: 12px; -fx-padding: 8px 12px;");
        }

        rowContainer.getChildren().add(messageLabel);
        chatMessageVBox.getChildren().add(rowContainer);

        // Auto-scroll to the absolute bottom row entry smoothly
        chatScrollPane.setVvalue(1.0);
    }
}

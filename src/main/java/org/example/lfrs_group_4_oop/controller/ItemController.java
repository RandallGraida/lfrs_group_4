package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;

import java.util.List;

/**
 * Manages the lifecycle and administration of lost and found items.
 * This controller provides the interface for adding new items, searching existing records,
 * and maintaining the status of reports.
 */
@SuppressWarnings("unused")
@org.springframework.web.bind.annotation.RestController
@org.springframework.web.bind.annotation.RequestMapping("/api")
public class ItemController {

    @FXML
    private TextField descriptionField;

    @FXML
    private TextField locationField;

    /** Dropdown selection for the current operational status (e.g., Lost, Found, Claimed). */
    @FXML
    private ComboBox<String> statusComboBox;

    /** Visual table displaying current item records to the user. */
    @FXML
    private TableView<Item> itemTable;

    /** Feedback label for operational status messages. */
    @FXML
    private Label statusLabel;

    private ItemModel itemModel;
    private ItemRepository itemRepository;
    private org.example.lfrs_group_4_oop.repository.CategoryRepository categoryRepository;
    private org.example.lfrs_group_4_oop.service.ItemMatcherService matcherService;

    // No-arg constructor for JavaFX
    public ItemController() {
    }

    // Autowired constructor for Spring Boot dependency injection
    @org.springframework.beans.factory.annotation.Autowired
    public ItemController(ItemRepository itemRepository, 
                          org.example.lfrs_group_4_oop.repository.CategoryRepository categoryRepository,
                          ItemModel itemModel, 
                          org.example.lfrs_group_4_oop.service.ItemMatcherService matcherService) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.itemModel = itemModel;
        this.matcherService = matcherService;
    }

    @org.springframework.web.bind.annotation.GetMapping("/items")
    public org.springframework.http.ResponseEntity<List<Item>> getItems(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String keyword,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer categoryId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer year,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer month,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer reporterId) {
        try {
            List<Item> items = itemRepository.searchWithFilters(keyword, status, categoryId, year, month, reporterId);
            return org.springframework.http.ResponseEntity.ok(items);
        } catch (Exception _) {
            return org.springframework.http.ResponseEntity.badRequest().build();
        }
    }

    @org.springframework.web.bind.annotation.GetMapping("/items/{id}")
    public org.springframework.http.ResponseEntity<Item> getItem(@org.springframework.web.bind.annotation.PathVariable Integer id) {
        Item item = itemRepository.findById(id);
        if (item != null) {
            return org.springframework.http.ResponseEntity.ok(item);
        }
        return org.springframework.http.ResponseEntity.notFound().build();
    }

    @org.springframework.web.bind.annotation.PostMapping("/items")
    public org.springframework.http.ResponseEntity<Item> registerItem(@org.springframework.web.bind.annotation.RequestBody Item item) {
        try {
            itemModel.registerItem(item);
            return org.springframework.http.ResponseEntity.ok(item);
        } catch (Exception _) {
            return org.springframework.http.ResponseEntity.badRequest().build();
        }
    }

    @org.springframework.web.bind.annotation.GetMapping("/items/{id}/matches")
    public org.springframework.http.ResponseEntity<List<Item>> getMatches(@org.springframework.web.bind.annotation.PathVariable Integer id) {
        Item item = itemRepository.findById(id);
        if (item != null) {
            List<Item> matches = matcherService.findMatches(item);
            return org.springframework.http.ResponseEntity.ok(matches);
        }
        return org.springframework.http.ResponseEntity.notFound().build();
    }

    @org.springframework.web.bind.annotation.GetMapping("/categories")
    public org.springframework.http.ResponseEntity<List<org.example.lfrs_group_4_oop.entity.Category>> getCategories() {
        return org.springframework.http.ResponseEntity.ok(categoryRepository.findAll());
    }

    /**
     * @param itemModel The domain model responsible for item-related business logic.
     * @param itemRepository The persistence repository for item data.
     */
    public void setDependencies(ItemModel itemModel, ItemRepository itemRepository) {
        this.itemModel = itemModel;
        this.itemRepository = itemRepository;
    }

    /**
     * Initializes the UI components.
     */
    @FXML
    public void initialize() {
        // Setup table columns and status options
        if (statusComboBox != null) {
            statusComboBox.getItems().addAll("Lost", "Found", "Claimed");
        }
    }

    /**
     * Handles the creation of a new item report.
     * Collects user input, constructs a transient {@link Item} entity, and submits it
     * for registration via the model. Refreshes the display table on success.
     */
    @FXML
    protected void onAddItemClick() {
        try {
            Item item = new Item();
            item.setDescription(descriptionField.getText());
            item.setLocation(locationField.getText());
            item.setStatus(statusComboBox.getValue());
            
            itemModel.registerItem(item);
            statusLabel.setText("Item added successfully.");
            refreshTable();
        } catch (Exception e) {
            statusLabel.setText("Error adding item: " + e.getMessage());
        }
    }

    /**
     * Synchronizes the UI table with the current state of the database.
     */
    private void refreshTable() {
        if (itemTable != null) {
            itemTable.getItems().setAll(itemRepository.findAll());
        }
    }
}

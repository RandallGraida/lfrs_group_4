package org.example.lfrs_group_4_oop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.dto.PaginatedResponse;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.model.ItemModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Manages the lifecycle and administration of lost and found items.
 * This controller provides the interface for adding new items, searching existing records,
 * and maintaining the status of reports.
 */
@SuppressWarnings("unused")
@org.springframework.web.bind.annotation.RestController
@org.springframework.web.bind.annotation.RequestMapping("/api")
public class ItemController {

    // --- YOUR JAVAFX UI COMPONENT FIELDS ---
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

    // --- DEPENDENCIES ---
    private ItemModel itemModel;
    private ItemRepository itemRepository;
    private org.example.lfrs_group_4_oop.repository.CategoryRepository categoryRepository;
    private org.example.lfrs_group_4_oop.service.ItemMatcherService matcherService;
    private org.example.lfrs_group_4_oop.service.ItemDataAggregator itemDataAggregator;
    private Executor backendReadExecutor;

    // No-arg constructor for JavaFX (Kept for your local testing)
    public ItemController() {
    }

    // Autowired constructor for Spring Boot dependency injection (Kept for your friend)
    @org.springframework.beans.factory.annotation.Autowired
    public ItemController(ItemRepository itemRepository,
                          org.example.lfrs_group_4_oop.repository.CategoryRepository categoryRepository,
                          ItemModel itemModel,
                          org.example.lfrs_group_4_oop.service.ItemMatcherService matcherService,
                          org.example.lfrs_group_4_oop.service.ItemDataAggregator itemDataAggregator,
                          @org.springframework.beans.factory.annotation.Qualifier("backendReadExecutor") Executor backendReadExecutor) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.itemModel = itemModel;
        this.matcherService = matcherService;
        this.itemDataAggregator = itemDataAggregator;
        this.backendReadExecutor = backendReadExecutor;
    }

    // ==========================================
    //       FRIEND'S SPRING BOOT WEB API
    // ==========================================

    @org.springframework.web.bind.annotation.GetMapping("/items")
    public CompletableFuture<org.springframework.http.ResponseEntity<?>> getItems(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String keyword,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer categoryId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer year,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer month,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer reporterId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String location,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer page,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer size) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ItemSearchCriteria criteria = new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, location);
                if (page == null && size == null) {
                    List<Item> items = itemRepository.searchWithFilters(criteria);
                    return org.springframework.http.ResponseEntity.ok(items);
                }

                int safePage = page == null ? 1 : page;
                int safeSize = size == null ? 20 : size;
                if (safePage < 1 || safeSize < 1) {
                    return org.springframework.http.ResponseEntity.badRequest().body("page and size must be positive.");
                }
                safeSize = Math.min(safeSize, 100);
                List<Item> items = itemRepository.searchWithFilters(criteria, safePage, safeSize);
                long totalItems = itemRepository.countWithFilters(criteria);
                PaginatedResponse<Item> response =
                        PaginatedResponse.of(items, safePage, safeSize, totalItems);
                return org.springframework.http.ResponseEntity.ok(response);
            } catch (Exception _) {
                return org.springframework.http.ResponseEntity.badRequest().build();
            }
        }, getReadExecutor());
    }

    @org.springframework.web.bind.annotation.GetMapping("/items/dashboard-metrics")
    public CompletableFuture<org.springframework.http.ResponseEntity<DashboardMetrics>> getDashboardMetrics(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String keyword,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer categoryId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer year,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer month,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Integer reporterId,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String location) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ItemSearchCriteria criteria = new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, location);
                return org.springframework.http.ResponseEntity.ok(itemRepository.countMetricsWithFilters(criteria));
            } catch (Exception _) {
                return org.springframework.http.ResponseEntity.badRequest().build();
            }
        }, getReadExecutor());
    }

    @org.springframework.web.bind.annotation.GetMapping("/items/{id}")
    public CompletableFuture<org.springframework.http.ResponseEntity<Item>> getItem(@org.springframework.web.bind.annotation.PathVariable Integer id) {
        return CompletableFuture.supplyAsync(() -> {
            Item item = itemRepository.findById(id);
            if (item != null) {
                return org.springframework.http.ResponseEntity.ok(item);
            }
            return org.springframework.http.ResponseEntity.notFound().build();
        }, getReadExecutor());
    }

    @org.springframework.web.bind.annotation.PostMapping("/items")
    public org.springframework.http.ResponseEntity<?> registerItem(@org.springframework.web.bind.annotation.RequestBody Item item) {
        try {
            itemModel.registerItem(item);
            return org.springframework.http.ResponseEntity.ok(item);
        } catch (Exception e) {
            System.err.println("Error registering item: " + e.getMessage());
            e.printStackTrace();
            return org.springframework.http.ResponseEntity.badRequest().body("Failed to register item: " + e.getMessage());
        }
    }

    @org.springframework.web.bind.annotation.PutMapping("/items/{id}/status")
    public org.springframework.http.ResponseEntity<Item> updateStatus(
            @org.springframework.web.bind.annotation.PathVariable Integer id,
            @org.springframework.web.bind.annotation.RequestBody java.util.Map<String, String> body) {
        try {
            String status = body.get("status");
            itemRepository.updateStatus(id, status);
            Item updated = itemRepository.findById(id);
            return updated == null
                    ? org.springframework.http.ResponseEntity.notFound().build()
                    : org.springframework.http.ResponseEntity.ok(updated);
        } catch (Exception _) {
            return org.springframework.http.ResponseEntity.badRequest().build();
        }
    }

    @org.springframework.web.bind.annotation.PutMapping("/items")
    public org.springframework.http.ResponseEntity<Item> updateItem(@org.springframework.web.bind.annotation.RequestBody Item item) {
        try {
            if (item == null || item.getId() == null) {
                return org.springframework.http.ResponseEntity.badRequest().build();
            }
            itemRepository.update(item);
            Item updated = itemRepository.findById(item.getId());
            return updated == null
                    ? org.springframework.http.ResponseEntity.notFound().build()
                    : org.springframework.http.ResponseEntity.ok(updated);
        } catch (Exception _) {
            return org.springframework.http.ResponseEntity.badRequest().build();
        }
    }

    @org.springframework.web.bind.annotation.GetMapping("/items/{id}/matches")
    public CompletableFuture<org.springframework.http.ResponseEntity<List<Item>>> getMatches(@org.springframework.web.bind.annotation.PathVariable Integer id) {
        return CompletableFuture.supplyAsync(() -> {
            Item item = itemRepository.findById(id);
            if (item != null) {
                List<Item> matches = matcherService.findMatches(item);
                return org.springframework.http.ResponseEntity.ok(matches);
            }
            return org.springframework.http.ResponseEntity.notFound().build();
        }, getReadExecutor());
    }

    @org.springframework.web.bind.annotation.GetMapping("/categories")
    public CompletableFuture<org.springframework.http.ResponseEntity<List<org.example.lfrs_group_4_oop.entity.Category>>> getCategories() {
        return CompletableFuture.supplyAsync(
                () -> org.springframework.http.ResponseEntity.ok(categoryRepository.findAll()),
                getReadExecutor());
    }

    private Executor getReadExecutor() {
        return backendReadExecutor != null ? backendReadExecutor : CompletableFuture.delayedExecutor(0, java.util.concurrent.TimeUnit.MILLISECONDS);
    }

    private ItemDisplayDto toFallbackDisplayDto(Item item) {
        return new ItemDisplayDto.Builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imagePath(item.getImagePath())
                .categoryName(item.getCategoryId() == null ? "Uncategorized" : String.valueOf(item.getCategoryId()))
                .status(item.getStatus())
                .location(item.getLocation())
                .rawDate(item.getDateReported())
                .reporterName(item.getReporterName())
                .build();
    }

    // ==========================================
    //       YOUR JAVAFX UI DESKTOP FUNCTIONS
    // ==========================================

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

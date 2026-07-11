package org.example.lfrs_group_4_oop.feature.items.api.controller;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemMatcherService;
import org.example.lfrs_group_4_oop.feature.identity.api.support.AuthTokenService;

import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.items.api.dto.PaginatedResponse;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/api")
public class ItemApiController {

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final ItemModel itemModel;
    private final ItemMatcherService matcherService;
    @SuppressWarnings("unused")
    private final ItemDataAggregator itemDataAggregator;
    private final Executor backendReadExecutor;
    private final AuthTokenService authTokenService = new AuthTokenService();
    private ArchivedItemRepository archivedItemRepository;

    public ItemApiController(ItemRepository itemRepository,
                             CategoryRepository categoryRepository,
                             ItemModel itemModel,
                             ItemMatcherService matcherService,
                             ItemDataAggregator itemDataAggregator,
                             @Qualifier("backendReadExecutor") Executor backendReadExecutor) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.itemModel = itemModel;
        this.matcherService = matcherService;
        this.itemDataAggregator = itemDataAggregator;
        this.backendReadExecutor = backendReadExecutor;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    void setArchivedItemRepository(ArchivedItemRepository archivedItemRepository) {
        this.archivedItemRepository = archivedItemRepository;
    }

    @GetMapping("/items")
    public CompletableFuture<ResponseEntity<?>> getItems(@RequestParam(required = false) String keyword,
                                                         @RequestParam(required = false) String status,
                                                         @RequestParam(required = false) Integer categoryId,
                                                         @RequestParam(required = false) Integer year,
                                                         @RequestParam(required = false) Integer month,
                                                         @RequestParam(required = false) Integer reporterId,
                                                         @RequestParam(required = false) String location,
                                                         @RequestParam(required = false) Integer page,
                                                         @RequestParam(required = false) Integer size) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ItemSearchCriteria criteria = new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, location);
                if (page == null && size == null) {
                    return ResponseEntity.ok(itemRepository.searchWithFilters(criteria));
                }

                int safePage = page == null ? 1 : page;
                int safeSize = size == null ? 20 : size;
                if (safePage < 1 || safeSize < 1) {
                    return ResponseEntity.badRequest().body("page and size must be positive.");
                }
                safeSize = Math.min(safeSize, 100);
                List<Item> items = itemRepository.searchWithFilters(criteria, safePage, safeSize);
                long totalItems = itemRepository.countWithFilters(criteria);
                return ResponseEntity.ok(PaginatedResponse.of(items, safePage, safeSize, totalItems));
            } catch (Exception _) {
                return ResponseEntity.badRequest().build();
            }
        }, getReadExecutor());
    }

    @GetMapping("/items/dashboard-metrics")
    public CompletableFuture<ResponseEntity<DashboardMetrics>> getDashboardMetrics(@RequestParam(required = false) String keyword,
                                                                                   @RequestParam(required = false) String status,
                                                                                   @RequestParam(required = false) Integer categoryId,
                                                                                   @RequestParam(required = false) Integer year,
                                                                                   @RequestParam(required = false) Integer month,
                                                                                   @RequestParam(required = false) Integer reporterId,
                                                                                   @RequestParam(required = false) String location) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ItemSearchCriteria criteria = new ItemSearchCriteria(keyword, status, categoryId, year, month, reporterId, location);
                return ResponseEntity.ok(itemRepository.countMetricsWithFilters(criteria));
            } catch (Exception _) {
                return ResponseEntity.badRequest().build();
            }
        }, getReadExecutor());
    }

    @GetMapping("/items/{id}")
    public CompletableFuture<ResponseEntity<Item>> getItem(@PathVariable Integer id) {
        return CompletableFuture.supplyAsync(() -> {
            Item item = itemRepository.findById(id);
            return item != null ? ResponseEntity.ok(item) : ResponseEntity.notFound().build();
        }, getReadExecutor());
    }

    @PostMapping("/items")
    public ResponseEntity<?> registerItem(@RequestBody Item item,
                                          @RequestHeader(value = "Authorization", required = false) String authorization,
                                          @RequestHeader(value = "X-LFRS-Role", required = false) String legacyRole) {
        try {
            String role = authTokenService.resolveRole(authorization, legacyRole).orElse(null);
            if (role == null) {
                return ResponseEntity.status(403).build();
            }
            if (ItemModel.STATUS_LOST.equalsIgnoreCase(item.getStatus())) {
                if (!UserModel.ROLE_ADMIN.equalsIgnoreCase(role)) {
                    return ResponseEntity.status(403).build();
                }
                if (item.getHighValue() == null) {
                    return ResponseEntity.badRequest().body("High-value classification is required.");
                }
            }
            itemModel.registerItem(item);
            return ResponseEntity.ok(item);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to register item: " + e.getMessage());
        }
    }

    @PutMapping("/items/{id}/status")
    public ResponseEntity<Item> updateStatus(@PathVariable Integer id,
                                             @RequestBody Map<String, String> body,
                                             @RequestHeader(value = "Authorization", required = false) String authorization,
                                             @RequestHeader(value = "X-LFRS-Role", required = false) String legacyRole) {
        if (!UserModel.ROLE_ADMIN.equalsIgnoreCase(authTokenService.resolveRole(authorization, legacyRole).orElse(null))) {
            return ResponseEntity.status(403).build();
        }
        try {
            itemRepository.updateStatus(id, body.get("status"));
            Item updated = itemRepository.findById(id);
            return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
        } catch (Exception _) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/items")
    public ResponseEntity<Item> updateItem(@RequestBody Item item,
                                           @RequestHeader(value = "Authorization", required = false) String authorization,
                                           @RequestHeader(value = "X-LFRS-Role", required = false) String legacyRole) {
        if (!UserModel.ROLE_ADMIN.equalsIgnoreCase(authTokenService.resolveRole(authorization, legacyRole).orElse(null))) {
            return ResponseEntity.status(403).build();
        }
        try {
            if (item == null || item.getId() == null) {
                return ResponseEntity.badRequest().build();
            }
            itemRepository.update(item);
            Item updated = itemRepository.findById(item.getId());
            return updated == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(updated);
        } catch (Exception _) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/items/{id}/classification")
    public ResponseEntity<?> updateClassification(@PathVariable Integer id,
                                                  @RequestBody Map<String, Boolean> body,
                                                  @RequestHeader(value = "Authorization", required = false) String authorization,
                                                  @RequestHeader(value = "X-LFRS-Role", required = false) String legacyRole) {
        String role = authTokenService.resolveRole(authorization, legacyRole).orElse(null);
        if (!UserModel.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).build();
        }
        Boolean highValue = body.get("highValue");
        if (highValue == null) {
            return ResponseEntity.badRequest().build();
        }
        itemRepository.updateHighValue(id, highValue);
        return ResponseEntity.ok(itemRepository.findById(id));
    }

    @GetMapping("/archived-items")
    public ResponseEntity<?> getArchivedItems(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "20") int size,
                                              @RequestHeader(value = "Authorization", required = false) String authorization,
                                              @RequestHeader(value = "X-LFRS-Role", required = false) String legacyRole) {
        String role = authTokenService.resolveRole(authorization, legacyRole).orElse(null);
        if (!UserModel.ROLE_ADMIN.equalsIgnoreCase(role)) {
            return ResponseEntity.status(403).build();
        }
        if (archivedItemRepository == null) {
            return ResponseEntity.internalServerError().build();
        }
        int safeSize = Math.max(1, Math.min(size, 100));
        int safePage = Math.max(1, page);
        var items = archivedItemRepository.findAll(safePage, safeSize);
        return ResponseEntity.ok(PaginatedResponse.of(items, safePage, safeSize, archivedItemRepository.count()));
    }

    @GetMapping("/items/{id}/matches")
    public CompletableFuture<ResponseEntity<List<Item>>> getMatches(@PathVariable Integer id) {
        return CompletableFuture.supplyAsync(() -> {
            Item item = itemRepository.findById(id);
            if (item == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(matcherService.findMatches(item));
        }, getReadExecutor());
    }

    @GetMapping("/categories")
    public CompletableFuture<ResponseEntity<List<Category>>> getCategories() {
        return CompletableFuture.supplyAsync(() -> ResponseEntity.ok(categoryRepository.findAll()), getReadExecutor());
    }

    private Executor getReadExecutor() {
        return backendReadExecutor != null
                ? backendReadExecutor
                : CompletableFuture.delayedExecutor(0, TimeUnit.MILLISECONDS);
    }
}

package org.example.lfrs_group_4_oop.feature.items.api.controller;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.identity.api.support.AuthTokenService;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemMatcherService;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ItemApiControllerAuthTest {

    @Test
    void updateClassificationAllowsValidBearerToken() {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        ItemModel itemModel = new ItemModel(null, null) {
        };
        ItemMatcherService matcherService = new ItemMatcherService(null) {
            @Override
            public List<Item> findMatches(Item lostItem) {
                return List.of();
            }
        };
        ItemDataAggregator itemDataAggregator = new ItemDataAggregator(null) {
        };

        Item item = new Item();
        item.setId(4);
        item.setTitle("Phone");
        when(itemRepository.findById(4)).thenReturn(item);

        ItemApiController controller = new ItemApiController(
                itemRepository,
                categoryRepository,
                itemModel,
                matcherService,
                itemDataAggregator,
                Runnable::run);

        AuthTokenService authTokenService = new AuthTokenService();
        String token = authTokenService.issueToken(new User(1, "Admin", "admin@example.com", "password", UserModel.ROLE_ADMIN));

        ResponseEntity<?> response = controller.updateClassification(4, Map.of("highValue", true), "Bearer " + token, null);

        assertEquals(200, response.getStatusCode().value());
        Item updated = (Item) response.getBody();
        assertEquals(4, updated.getId());
    }

    @Test
    void updateClassificationRejectsMissingAuth() {
        ItemApiController controller = new ItemApiController(
                mock(ItemRepository.class),
                mock(CategoryRepository.class),
                new ItemModel(null, null) {
                },
                new ItemMatcherService(null) {
                    @Override
                    public List<Item> findMatches(Item lostItem) {
                        return List.of();
                    }
                },
                new ItemDataAggregator(null) {
                },
                Runnable::run);

        ResponseEntity<?> response = controller.updateClassification(4, Map.of("highValue", true), null, null);

        assertEquals(403, response.getStatusCode().value());
    }

    @Test
    void updateStatusRejectsMissingAuth() {
        ItemApiController controller = new ItemApiController(
                mock(ItemRepository.class),
                mock(CategoryRepository.class),
                new ItemModel(null, null) {
                },
                new ItemMatcherService(null) {
                    @Override
                    public List<Item> findMatches(Item lostItem) {
                        return List.of();
                    }
                },
                new ItemDataAggregator(null) {
                },
                Runnable::run);

        ResponseEntity<Item> response = controller.updateStatus(4, Map.of("status", "Claimed"), null, null);

        assertEquals(403, response.getStatusCode().value());
    }
}

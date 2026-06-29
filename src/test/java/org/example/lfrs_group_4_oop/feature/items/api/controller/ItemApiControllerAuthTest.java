package org.example.lfrs_group_4_oop.feature.items.api.controller;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.identity.api.support.AuthTokenService;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemDataAggregator;
import org.example.lfrs_group_4_oop.feature.items.api.service.ItemMatcherService;
import org.example.lfrs_group_4_oop.feature.reporting.api.dto.DashboardMetrics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
class ItemApiControllerAuthTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ItemRepository itemRepository;

    @MockBean
    private CategoryRepository categoryRepository;

    @MockBean
    private ItemModel itemModel;

    @MockBean
    private ItemMatcherService matcherService;

    @MockBean
    private ItemDataAggregator itemDataAggregator;

    @MockBean
    private ArchivedItemRepository archivedItemRepository;

    @MockBean
    private UserModel userModel;

    @Test
    void updateClassificationAllowsValidBearerToken() throws Exception {
        Item item = new Item();
        item.setId(4);
        item.setTitle("Phone");
        when(itemRepository.findById(4)).thenReturn(item);

        AuthTokenService authTokenService = new AuthTokenService();
        String token = authTokenService.issueToken(new User(1, "Admin", "admin@example.com", "password", UserModel.ROLE_ADMIN));

        mockMvc.perform(put("/api/items/4/classification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + token)
                        .content("{\"highValue\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(4));
    }

    @Test
    void updateClassificationRejectsMissingAuth() throws Exception {
        mockMvc.perform(put("/api/items/4/classification")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"highValue\":true}"))
                .andExpect(status().isForbidden());
    }
}

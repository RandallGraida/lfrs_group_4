package org.example.lfrs_group_4_oop.testing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
@Tag("smoke")
@Tag("sanity")
@Tag("regression")
class BackendSmokeTest extends BackendTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void seedDatabase() {
        DatabaseManager.initializeDatabase();
    }

    @Test
    void coreBackendRoutesRespond() throws Exception {
        String token = loginAndGetToken(mockMvc, objectMapper, ADMIN_EMAIL, ADMIN_PASSWORD);
        assertFalse(token.isBlank());

        MvcResult categoriesResult = performAsync(mockMvc, get("/api/categories"));
        assertTrue(categoriesResult.getResponse().getStatus() == 200);
        JsonNode categories = objectMapper.readTree(categoriesResult.getResponse().getContentAsByteArray());
        assertTrue(categories.isArray());
        assertFalse(categories.isEmpty());

        MvcResult itemsResult = performAsync(mockMvc, get("/api/items")
                .param("page", "1")
                .param("size", "1"));
        assertTrue(itemsResult.getResponse().getStatus() == 200);
        JsonNode items = objectMapper.readTree(itemsResult.getResponse().getContentAsByteArray());
        assertTrue(items.path("items").isArray());

        MvcResult trendsResult = performAsync(mockMvc, get("/api/reports/trends"));
        assertTrue(trendsResult.getResponse().getStatus() == 200);
        JsonNode trends = objectMapper.readTree(trendsResult.getResponse().getContentAsByteArray());
        assertNotNull(trends.path("totalTrend"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"missing@example.com","password":"wrong"}
                                """))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.status().isUnauthorized());
    }
}

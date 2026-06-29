package org.example.lfrs_group_4_oop.testing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claim;
import org.example.lfrs_group_4_oop.feature.claims.api.domain.Claimant;
import org.example.lfrs_group_4_oop.feature.claims.api.dto.ClaimSubmissionDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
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

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
@Tag("acceptance")
@Tag("functional")
@Tag("regression")
class BackendAcceptanceTest extends BackendTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void seedDatabase() {
        DatabaseManager.initializeDatabase();
    }

    @Test
    void adminCanCreateFoundItemAndClaimantCanClaimIt() throws Exception {
        String adminToken = loginAndGetToken(mockMvc, objectMapper, ADMIN_EMAIL, ADMIN_PASSWORD);

        String itemTitle = "Acceptance Found Item " + System.nanoTime();
        String itemPayload = """
                {
                  "title": "%s",
                  "description": "Blue backpack found near the library",
                  "status": "Found",
                  "location": "Library",
                  "categoryId": 1,
                  "reporterId": 1,
                  "dateReported": "%s"
                }
                """.formatted(itemTitle, LocalDateTime.now().minusMinutes(5));

        MvcResult createResult = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsByteArray());
        int itemId = created.path("id").asInt();
        assertTrue(itemId > 0);

        MvcResult fetchResult = performAsync(mockMvc, get("/api/items/" + itemId));
        assertEquals(200, fetchResult.getResponse().getStatus());
        assertEquals(itemTitle, objectMapper.readTree(fetchResult.getResponse().getContentAsByteArray()).path("title").asText());

        Claimant claimant = new Claimant(null, "Acceptance Claimant", "ACCEPT-001");
        Claim claim = new Claim(null, itemId, null, null);
        ClaimSubmissionDto submission = new ClaimSubmissionDto(claim, claimant);

        mockMvc.perform(post("/api/claims")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(submission)))
                .andExpect(status().isCreated());

        MvcResult updatedResult = performAsync(mockMvc, get("/api/items/" + itemId));
        assertEquals(200, updatedResult.getResponse().getStatus());
        assertEquals("Claimed", objectMapper.readTree(updatedResult.getResponse().getContentAsByteArray()).path("status").asText());

        MvcResult trendResult = performAsync(mockMvc, get("/api/reports/trends"));
        assertEquals(200, trendResult.getResponse().getStatus());
        assertNotNull(objectMapper.readTree(trendResult.getResponse().getContentAsByteArray()).path("claimedTrend"));
    }
}

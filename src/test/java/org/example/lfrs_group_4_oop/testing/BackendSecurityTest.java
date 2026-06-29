package org.example.lfrs_group_4_oop.testing;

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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
@Tag("security")
@Tag("regression")
class BackendSecurityTest extends BackendTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void seedDatabase() {
        DatabaseManager.initializeDatabase();
    }

    @Test
    void lostItemCreationRejectsMissingAdminRoleAndMalformedTokens() throws Exception {
        String itemPayload = """
                {
                  "title": "Security Probe Lost Item",
                  "description": "Probe item",
                  "status": "Lost",
                  "location": "Security Lab",
                  "categoryId": 1,
                  "reporterId": 1,
                  "highValue": true,
                  "dateReported": "2026-01-01T10:00:00"
                }
                """;

        mockMvc.perform(post("/api/items")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemPayload))
                .andExpect(status().isForbidden());

        String standardUserToken = loginAndGetToken(mockMvc, objectMapper, "john.doe@example.com", "john123");

        mockMvc.perform(put("/api/items/1/classification")
                        .header("Authorization", "Bearer " + standardUserToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"highValue": true}
                                """))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/items/1/classification")
                        .header("Authorization", "Bearer definitely-not-a-real-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"highValue": true}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void queryInputsAndLoginFailuresAreHandledSafely() throws Exception {
        mockMvc.perform(get("/api/items")
                        .param("keyword", "' OR 1=1 --"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"john.doe@example.com","password":"wrong"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}

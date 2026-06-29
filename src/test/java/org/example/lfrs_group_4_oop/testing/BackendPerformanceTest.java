package org.example.lfrs_group_4_oop.testing;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
@Tag("performance")
@Tag("single-user-performance")
@Tag("regression")
class BackendPerformanceTest extends BackendTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void seedDatabase() {
        DatabaseManager.initializeDatabase();
    }

    @Test
    void singleUserItemListingStaysWithinAReasonableBudget() throws Exception {
        String adminToken = loginAndGetToken(mockMvc, objectMapper, ADMIN_EMAIL, ADMIN_PASSWORD);

        List<Long> timings = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            long elapsed = timedNanos(() -> {
                try {
                    mockMvc.perform(get("/api/items")
                                    .header("Authorization", "Bearer " + adminToken)
                                    .param("page", "1")
                                    .param("size", "5"))
                            .andExpect(status().isOk());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            timings.add(elapsed);
        }

        long worst = timings.stream().mapToLong(Long::longValue).max().orElseThrow();
        long average = (long) timings.stream().mapToLong(Long::longValue).average().orElseThrow();
        assertTrue(Duration.ofNanos(worst).toMillis() < 2500, "Worst-case single-user request was too slow");
        assertTrue(Duration.ofNanos(average).toMillis() < 1500, "Average single-user request was too slow");
    }
}

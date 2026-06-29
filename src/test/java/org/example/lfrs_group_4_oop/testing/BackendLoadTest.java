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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = org.example.lfrs_group_4_oop.shared.LfrsApplication.class, properties = {
        "spring.datasource.url=jdbc:sqlite:src/main/resources/org/example/lfrs_group_4_oop/database/lfrs.db",
        "spring.datasource.driver-class-name=org.sqlite.JDBC"
})
@AutoConfigureMockMvc
@Tag("load")
@Tag("regression")
class BackendLoadTest extends BackendTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeAll
    static void seedDatabase() {
        DatabaseManager.initializeDatabase();
    }

    @Test
    void concurrentItemListingRequestsCompleteSuccessfully() throws Exception {
        String adminToken = loginAndGetToken(mockMvc, objectMapper, ADMIN_EMAIL, ADMIN_PASSWORD);

        int concurrency = 12;
        int requests = 24;
        ExecutorService pool = Executors.newFixedThreadPool(concurrency);
        CountDownLatch start = new CountDownLatch(1);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < requests; i++) {
            tasks.add(() -> {
                start.await(10, TimeUnit.SECONDS);
                mockMvc.perform(get("/api/items")
                                .header("Authorization", "Bearer " + adminToken)
                                .param("page", "1")
                                .param("size", "5"))
                        .andExpect(status().isOk());
                return null;
            });
        }

        List<Future<Void>> futures = new ArrayList<>();
        for (Callable<Void> task : tasks) {
            futures.add(pool.submit(task));
        }

        long startNanos = System.nanoTime();
        start.countDown();

        for (Future<Void> future : futures) {
            future.get(20, TimeUnit.SECONDS);
        }

        long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNanos);
        pool.shutdownNow();
        assertTrue(elapsedMillis < 20_000, "Load run took too long");
        assertEquals(requests, futures.size());
    }
}

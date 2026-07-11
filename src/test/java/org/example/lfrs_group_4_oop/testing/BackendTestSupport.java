package org.example.lfrs_group_4_oop.testing;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.lfrs_group_4_oop.feature.shared.api.persistence.database.DatabaseManager;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;

public abstract class BackendTestSupport extends AbstractPostgresTest {

    protected static final String ADMIN_EMAIL = "randall.graida@gmail.com";
    protected static final String ADMIN_PASSWORD = "randall123";

    protected void resetDatabase() {
        DatabaseManager.initializeDatabase();
    }

    protected String loginAndGetToken(MockMvc mockMvc, ObjectMapper objectMapper, String email, String password) throws Exception {
        String payload = """
                {
                  "email": "%s",
                  "password": "%s"
                }
                """.formatted(email, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andReturn();

        if (result.getResponse().getStatus() < 200 || result.getResponse().getStatus() >= 300) {
            throw new AssertionError("Login failed with status " + result.getResponse().getStatus() + ": " + result.getResponse().getContentAsString());
        }

        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsByteArray());
        return root.path("accessToken").asText();
    }

    protected MvcResult performAsync(MockMvc mockMvc, RequestBuilder requestBuilder) throws Exception {
        ResultActions started = mockMvc.perform(requestBuilder)
                .andExpect(request().asyncStarted());
        MvcResult mvcResult = started.andReturn();
        return mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch(mvcResult))
                .andReturn();
    }

    protected String jsonValue(ObjectMapper objectMapper, MvcResult result, String path) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsByteArray()).path(path).asText();
    }

    protected long timedNanos(Runnable action) {
        long start = System.nanoTime();
        action.run();
        return System.nanoTime() - start;
    }
}

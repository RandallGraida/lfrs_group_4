package org.example.lfrs_group_4_oop.feature.shared.api.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiChatRequest;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiChatResponse;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiParseSearchRequest;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.feature.items.api.dto.PaginatedResponse;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

/**
 * Reusable network utility for making standard HTTP REST requests from the JavaFX Client to the Spring Boot standalone Server.
 */
public final class HttpClientUtils {

    private static final String BASE_URL = System.getProperty("LFRS_BACKEND_URL", 
            System.getenv().getOrDefault("LFRS_BACKEND_URL", "https://web-production-4733e.up.railway.app"));

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    private static Boolean isOfflineCached = null;
    private static volatile String currentRole;
    private static volatile String accessToken;

    private HttpClientUtils() {
        // Utility class
    }

    public static boolean isServerOffline() {
        if (isOfflineCached != null) {
            return isOfflineCached;
        }
        try {
            java.net.URL url = java.net.URI.create(BASE_URL + "/api/categories").toURL();            java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(4000); // 4000ms for remote cloud database
            conn.setReadTimeout(4000);
            conn.connect();
            conn.getResponseCode();
            isOfflineCached = false;
            return false;
        } catch (Exception e) {
            isOfflineCached = true;
            return true;
        }
    }

    public static boolean isHttpMode() {
        return "true".equalsIgnoreCase(System.getProperty("LFRS_CLIENT_MODE"));
    }

    public static void setCurrentRole(String role) {
        currentRole = role;
    }

    public static void setAccessToken(String token) {
        accessToken = token;
    }

    public static void clearSecurityContext() {
        currentRole = null;
        accessToken = null;
    }

    private static HttpRequest.Builder requestBuilder(String path) {
        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(BASE_URL + path));
        if (accessToken != null && !accessToken.isBlank()) {
            builder.header("Authorization", "Bearer " + accessToken);
        } else if (currentRole != null && !currentRole.isBlank()) {
            builder.header("X-LFRS-Role", currentRole);
        }
        return builder;
    }

    /**
     * Executes an HTTP GET request and maps the JSON response to the specified Class.
     */
    public static <T> T get(String path, Class<T> responseClass) {
        try {
            HttpRequest request = requestBuilder(path)
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(), responseClass);
            }
            throw new RuntimeException("HTTP GET failed with status: " + response.statusCode());
        } catch (Exception e) {
            throw new RuntimeException("GET Request failed: " + e.getMessage(), e);
        }
    }

    /**
     * Executes an HTTP GET request and maps the JSON array response to a List of the specified Class.
     */
    public static <T> List<T> getList(String path, Class<T> elementClass) {
        try {
            HttpRequest request = requestBuilder(path)
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(),
                        mapper.getTypeFactory().constructCollectionType(List.class, elementClass));
            }
            throw new RuntimeException("HTTP GET List failed with status: " + response.statusCode());
        } catch (Exception e) {
            throw new RuntimeException("GET List Request failed: " + e.getMessage(), e);
        }
    }

    /**
     * Executes an HTTP GET request and maps a PaginatedResponse envelope.
     */
    public static <T> PaginatedResponse<T> getPaginated(String path, Class<T> elementClass) {
        try {
            HttpRequest request = requestBuilder(path)
                    .timeout(Duration.ofSeconds(5))
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(),
                        mapper.getTypeFactory().constructParametricType(PaginatedResponse.class, elementClass));
            }
            throw new RuntimeException("HTTP GET Paginated failed with status: " + response.statusCode());
        } catch (Exception e) {
            throw new RuntimeException("GET Paginated Request failed: " + e.getMessage(), e);
        }
    }

    /**
     * Executes an HTTP POST request and maps the JSON response.
     */
    public static <T> T post(String path, Object body, Class<T> responseClass) {
        return post(path, body, responseClass, Duration.ofSeconds(5));
    }

    private static <T> T post(String path, Object body, Class<T> responseClass, Duration timeout) {
        try {
            String jsonPayload = mapper.writeValueAsString(body);
            HttpRequest request = requestBuilder(path)
                    .timeout(timeout)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                if (responseClass == Void.class || responseClass == null) {
                    return null;
                }
                return mapper.readValue(response.body(), responseClass);
            }
            throw new RuntimeException("HTTP POST failed with status: " + response.statusCode() + ", response: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("POST Request failed: " + e.getMessage(), e);
        }
    }

    public static String postChat(String message) {
        AiChatResponse response = post("/api/ai/chat", new AiChatRequest(message), AiChatResponse.class, Duration.ofSeconds(8));
        return response == null ? "" : response.response();
    }

    public static ItemSearchCriteria postParseSearch(String query) {
        return post("/api/ai/parse-search", new AiParseSearchRequest(query), ItemSearchCriteria.class, Duration.ofSeconds(35));
    }

    /**
     * Executes an HTTP PUT request.
     */
    public static <T> T put(String path, Object body, Class<T> responseClass) {
        try {
            String jsonPayload = mapper.writeValueAsString(body);
            HttpRequest request = requestBuilder(path)
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonPayload))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return mapper.readValue(response.body(), responseClass);
            }
            throw new RuntimeException("HTTP PUT failed with status: " + response.statusCode() + ", response: " + response.body());
        } catch (Exception e) {
            throw new RuntimeException("PUT Request failed: " + e.getMessage(), e);
        }
    }
}

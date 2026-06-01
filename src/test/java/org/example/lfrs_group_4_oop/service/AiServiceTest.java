package org.example.lfrs_group_4_oop.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.lfrs_group_4_oop.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpClient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentCaptor.forClass;

class AiServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void chatBuildsPromptWithRecentItemsAndPolicyWithoutReporterData() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        Item item = new Item();
        item.setId(12);
        item.setTitle("Red Umbrella");
        item.setDescription("Small folding umbrella");
        item.setStatus("Found");
        item.setLocation("Library");
        item.setCategoryId(3);
        item.setReporterName("Private Reporter");
        item.setDateReported(LocalDateTime.of(2026, 5, 31, 9, 30));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100))).thenReturn(List.of(item));
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(3, "Accessories")));

        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("The umbrella is listed as found."));

        String response = service.chat("Is there an umbrella?");

        assertEquals("The umbrella is listed as found.", response);
        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("PUP Administrative Office"));
        assertTrue(prompt.contains("student ID and proof of ownership"));
        assertTrue(prompt.contains("Red Umbrella"));
        assertTrue(prompt.contains("Accessories"));
        assertTrue(prompt.contains("Ranked LFRS candidates"));
        assertTrue(prompt.contains("direct conclusion"));
        assertTrue(prompt.contains("2 to 4 short paragraphs or bullets"));
        assertTrue(prompt.contains("confidence=possible match"));
        assertFalse(prompt.contains("Private Reporter"));
        @SuppressWarnings("unchecked")
        Map<String, Object> generationConfig = (Map<String, Object>) service.lastRequest().get("generationConfig");
        assertEquals(768, generationConfig.get("maxOutputTokens"));
        verify(itemRepository).searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100));
    }

    @Test
    void chatLostQueryRetrievesFoundCandidatesAndRanksBestMatch() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(
                new Category(3, "Personal Items"),
                new Category(4, "Other")));
        Item bestMatch = item(22, "Found Keys", "A set of keys with a red Lego keychain.", "Found",
                "Parking Lot", 3, LocalDateTime.of(2026, 5, 31, 8, 0));
        Item weakMatch = item(23, "Found Umbrella", "Black folding umbrella.", "Found",
                "Library", 4, LocalDateTime.of(2026, 5, 30, 8, 0));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(weakMatch, bestMatch));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("I found a likely match: #22."));

        service.chat("I lost my keys with a red Lego keychain near the parking lot.");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("preferredStatus=Found"));
        assertTrue(prompt.contains("#22"));
        assertFalse(prompt.contains("#23"));
        assertTrue(prompt.contains("reasons=keys"));
        assertTrue(prompt.contains("confidence=likely match"));
        verify(itemRepository).searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100));
    }

    @Test
    void chatFoundQueryRetrievesLostCandidates() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(3, "Personal Items")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(30, "Lost Blue Wallet", "Blue wallet with student ID.", "Lost",
                        "Gym", 3, LocalDateTime.of(2026, 5, 29, 10, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("This may match #30."));

        service.chat("I found a blue wallet at the gym.");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("preferredStatus=Lost"));
        assertTrue(prompt.contains("#30"));
    }

    @Test
    void chatShortLostBackpackQueryRetrievesFoundCandidates() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(6, "Bags & Accessories")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(570, "Found Black Backpack", "A black JanSport backpack with a water bottle pocket.", "Found",
                        "Main Library", 6, LocalDateTime.of(2026, 5, 28, 10, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("A found backpack may match."));

        service.chat("backpack lost");

        org.mockito.ArgumentCaptor<ItemSearchCriteria> criteriaCaptor = forClass(ItemSearchCriteria.class);
        verify(itemRepository).searchWithFilters(criteriaCaptor.capture(), eq(1), eq(100));
        assertEquals("Found", criteriaCaptor.getValue().status());
        assertNull(criteriaCaptor.getValue().categoryId());
        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("preferredStatus=Found"));
        assertTrue(prompt.contains("userLostItem=true"));
        assertTrue(prompt.contains("only Found candidates are claimable matches"));
        assertTrue(prompt.contains("#570"));
    }

    @Test
    void chatBareBackpackQuerySearchesFoundBackpacks() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(6, "Bags & Accessories")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(571, "Found Black Backpack", "A black backpack with a front pocket.", "Found",
                        "Main Library", 6, LocalDateTime.of(2026, 5, 30, 10, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("A backpack is visible in the found reports."));

        service.chat("backpack");

        org.mockito.ArgumentCaptor<ItemSearchCriteria> criteriaCaptor = forClass(ItemSearchCriteria.class);
        verify(itemRepository).searchWithFilters(criteriaCaptor.capture(), eq(1), eq(100));
        assertEquals("Found", criteriaCaptor.getValue().status());
        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("flow=LOST_ITEM"));
        assertTrue(prompt.contains("#571"));
        assertFalse(prompt.contains("No likely matching recent items"));
    }

    @Test
    void chatPluralIphonesQueryMatchesSingularIphoneReports() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(1, "Electronics")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(81, "Found iPhone with Cracked Screen", "An iPhone with a blue silicone case.", "Found",
                        "Main Gate", 1, LocalDateTime.of(2026, 5, 30, 10, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("An iPhone is visible in the found reports."));

        service.chat("iphones");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("preferredStatus=Found"));
        assertTrue(prompt.contains("keywords=iphone"));
        assertTrue(prompt.contains("#81"));
        assertFalse(prompt.contains("No likely matching recent items"));
    }

    @Test
    void chatDoesNotPresentLowScoreCandidateAsLikelyMatch() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(
                new Category(1, "Electronics"),
                new Category(6, "Bags & Accessories")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(88, "Found Laptop Charger", "White USB-C charger.", "Found",
                        "Computer Lab 1", 1, LocalDateTime.of(2026, 5, 28, 10, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("No matching found report is visible."));

        service.chat("I lost a black backpack near the library.");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("No likely matching recent items"));
        assertFalse(prompt.contains("#88"));
    }

    @Test
    void chatPolicyQuestionDoesNotTreatCandidatesAsMatches() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(3, "Personal Items")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(45, "Found Wallet", "Black leather wallet.", "Found",
                        "Admin Office", 3, LocalDateTime.of(2026, 5, 31, 8, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("Bring your ID and proof of ownership to the PUP Administrative Office."));

        service.chat("How do I claim an item in the PUP LFRS?");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("flow=CLAIM_HELP"));
        assertTrue(prompt.contains("Only items with Found status can be claimed"));
        assertFalse(prompt.contains("#45"));
    }

    @Test
    void chatUsesRecentMessagesForFollowUpContext() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(6, "Bags & Accessories")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(91, "Found Black Backpack", "Black backpack with a silver zipper.", "Found",
                        "Main Library", 6, LocalDateTime.of(2026, 5, 31, 8, 0))));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("That backpack may match #91."));

        service.chat("Was it found in the library?", List.of("User: I lost my black backpack."));

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("User: I lost my black backpack."));
        assertTrue(prompt.contains("preferredStatus=Found"));
        assertTrue(prompt.contains("#91"));
    }

    @Test
    void chatShortLostBackpackQueryWithNoFoundCandidateUsesNoFoundReportLanguage() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(6, "Bags & Accessories")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100))).thenReturn(List.of());
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("No matching found report is visible."));

        service.chat("backpack lost");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("No likely matching recent items"));
        assertTrue(prompt.contains("no matching found report is visible"));
        assertFalse(prompt.contains("existing lost reports"));
    }

    @Test
    void chatNoMatchPromptInstructsNoHallucinatedAvailability() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(1, "Electronics")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100))).thenReturn(List.of());
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("No matching recent report is visible."));

        service.chat("I lost a purple camera near the auditorium.");

        String prompt = service.lastPrompt();
        assertTrue(prompt.contains("No likely matching recent items"));
        assertTrue(prompt.contains("Do not invent available items"));
        assertTrue(prompt.contains("no matching found report is visible"));
    }

    @Test
    void parseSearchMapsStructuredJsonToCriteriaAndClearsReporterId() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(2, "Electronics")));
        CapturingAiService service = new CapturingAiService(itemRepository, categoryRepository, objectMapper,
                geminiText("""
                        {"keyword":"MacBook gym","status":"Found","categoryId":2,"year":2026,"month":5,"reporterId":99}
                        """));

        ItemSearchCriteria criteria = service.parseSearch("MacBook found last week near the gym");

        assertEquals("MacBook gym", criteria.keyword());
        assertEquals("Found", criteria.status());
        assertEquals(2, criteria.categoryId());
        assertEquals(2026, criteria.year());
        assertEquals(5, criteria.month());
        assertNull(criteria.reporterId());
        assertTrue(service.lastRequest().containsKey("generationConfig"));
    }

    @Test
    void chatWithStructuredIntentExtractionAndDoubleGroundedMatching() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(
                new Category(1, "Electronics"),
                new Category(2, "Bags")
        ));
        
        Item item = new Item();
        item.setId(42);
        item.setTitle("iPhone 15 Pro");
        item.setDescription("Blue color with a scratch");
        item.setStatus("Found");
        item.setLocation("Canteen");
        item.setCategoryId(1);
        item.setDateReported(LocalDateTime.of(2026, 5, 31, 10, 0));
        
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item));
                
        JsonNode intentResponse = geminiText("""
                {
                  "itemType": "phone",
                  "brandOrModel": "iphone 15",
                  "descriptors": ["blue", "scratch"],
                  "preferredStatus": "Found",
                  "locationHint": "canteen",
                  "categoryId": 1,
                  "year": 2026,
                  "month": 5,
                  "isClaimGuidance": false,
                  "isAvailabilityQuery": true
                }
                """);
        JsonNode finalResponse = geminiText("Yes, the iPhone 15 Pro #42 was found in the canteen.");
        
        List<JsonNode> responses = List.of(intentResponse, finalResponse);
        java.util.concurrent.atomic.AtomicInteger callCount = new java.util.concurrent.atomic.AtomicInteger(0);
        
        AiService service = new AiService(itemRepository, categoryRepository, objectMapper, HttpClient.newHttpClient(),
                "test-key", "gemini-3.5-flash", "https://example.test") {
            @Override
            protected JsonNode callGemini(Map<String, Object> requestBody) {
                int index = callCount.getAndIncrement();
                return responses.get(Math.min(index, responses.size() - 1));
            }
        };
        
        String answer = service.chat("I lost my blue iphone 15 near the canteen");
        assertEquals("Yes, the iPhone 15 Pro #42 was found in the canteen.", answer);
        assertEquals(2, callCount.get());
    }

    @Test
    void chatWithMalformedStructuredIntentExtractionFallsBackGracefully() throws Exception {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(1, "Electronics")));
        
        Item item = new Item();
        item.setId(55);
        item.setTitle("iPhone");
        item.setStatus("Found");
        item.setCategoryId(1);
        item.setDateReported(LocalDateTime.of(2026, 5, 31, 10, 0));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item));
                
        JsonNode malformedJson = geminiText("THIS IS NOT JSON");
        JsonNode finalResponse = geminiText("Grounded answer.");
        
        List<JsonNode> responses = List.of(malformedJson, finalResponse);
        java.util.concurrent.atomic.AtomicInteger callCount = new java.util.concurrent.atomic.AtomicInteger(0);
        
        AiService service = new AiService(itemRepository, categoryRepository, objectMapper, HttpClient.newHttpClient(),
                "test-key", "gemini-3.5-flash", "https://example.test") {
            @Override
            protected JsonNode callGemini(Map<String, Object> requestBody) {
                int index = callCount.getAndIncrement();
                return responses.get(Math.min(index, responses.size() - 1));
            }
        };
        
        String answer = service.chat("iphone lost");
        assertEquals("Grounded answer.", answer);
        assertEquals(2, callCount.get());
    }

    @Test
    void missingApiKeyFailsBeforeNetworkCall() {
        AiService service = new AiService(mock(ItemRepository.class), mock(CategoryRepository.class), objectMapper,
                HttpClient.newHttpClient(), "", "gemini-3.5-flash", "https://example.test");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.chat("hello"));

        assertEquals(503, exception.getStatusCode().value());
    }

    @Test
    void geminiErrorReasonIsReturnedForTroubleshooting() {
        AiService service = new AiService(mock(ItemRepository.class), mock(CategoryRepository.class), objectMapper,
                HttpClient.newHttpClient(), "test-key", "missing-model", "https://127.0.0.1:1");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.chat("hello"));

        assertEquals(502, exception.getStatusCode().value());
        assertTrue(exception.getReason().contains("Gemini API request failed"));
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "GEMINI_API_KEY", matches = ".+")
    @EnabledIfEnvironmentVariable(named = "GEMINI_LIVE_TEST", matches = "true")
    void liveGeminiSmokeReturnsGroundedChatTextWhenApiKeyIsConfigured() {
        ItemRepository itemRepository = mock(ItemRepository.class);
        CategoryRepository categoryRepository = mock(CategoryRepository.class);
        when(categoryRepository.findAll()).thenReturn(List.of(new Category(3, "Personal Items")));
        when(itemRepository.searchWithFilters(any(ItemSearchCriteria.class), eq(1), eq(100)))
                .thenReturn(List.of(item(4, "Found Keys", "A set of keys with a red Lego keychain.", "Found",
                        "Parking Lot", 3, LocalDateTime.of(2026, 5, 31, 8, 0))));
        AiService service = new AiService(itemRepository, categoryRepository, objectMapper, HttpClient.newHttpClient(),
                System.getenv("GEMINI_API_KEY"), "gemini-3.5-flash", "https://generativelanguage.googleapis.com/v1beta/models");

        String response = service.chat("I lost my keys with a red Lego keychain near the parking lot.");

        assertFalse(response.isBlank());
        assertTrue(response.toLowerCase().contains("key"));
    }

    private Item item(Integer id, String title, String description, String status, String location,
                      Integer categoryId, LocalDateTime dateReported) {
        Item item = new Item();
        item.setId(id);
        item.setTitle(title);
        item.setDescription(description);
        item.setStatus(status);
        item.setLocation(location);
        item.setCategoryId(categoryId);
        item.setDateReported(dateReported);
        item.setReporterName("Private Reporter");
        return item;
    }

    private JsonNode geminiText(String text) throws Exception {
        return objectMapper.readTree("""
                {
                  "candidates": [
                    {
                      "content": {
                        "parts": [
                          {"text": %s}
                        ]
                      }
                    }
                  ]
                }
                """.formatted(objectMapper.writeValueAsString(text)));
    }

    private static final class CapturingAiService extends AiService {
        private final JsonNode response;
        private Map<String, Object> lastRequest;

        private CapturingAiService(ItemRepository itemRepository,
                                   CategoryRepository categoryRepository,
                                   ObjectMapper objectMapper,
                                   JsonNode response) {
            super(itemRepository, categoryRepository, objectMapper, HttpClient.newHttpClient(),
                    "test-key", "gemini-3.5-flash", "https://example.test");
            this.response = response;
        }

        @Override
        protected JsonNode callGemini(Map<String, Object> requestBody) {
            lastRequest = requestBody;
            return response;
        }

        private String lastPrompt() {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> contents = (List<Map<String, Object>>) lastRequest.get("contents");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> parts = (List<Map<String, Object>>) contents.getFirst().get("parts");
            return (String) parts.getFirst().get("text");
        }

        private Map<String, Object> lastRequest() {
            return lastRequest;
        }
    }
}

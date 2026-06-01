package org.example.lfrs_group_4_oop.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.lfrs_group_4_oop.dto.ItemSearchCriteria;
import org.example.lfrs_group_4_oop.entity.Category;
import org.example.lfrs_group_4_oop.entity.Item;
import org.example.lfrs_group_4_oop.repository.CategoryRepository;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

/**
 * Lightweight Gemini API proxy for chatbot responses and natural-language search parsing.
 */
@Service
public class AiService {

    private static final int CONTEXT_ITEM_LIMIT = 100;
    private static final int RANKED_CHAT_ITEM_LIMIT = 8;
    private static final int MIN_LIKELY_MATCH_SCORE = 18;
    private static final int CHAT_MAX_OUTPUT_TOKENS = 768;
    private static final int SEARCH_MAX_OUTPUT_TOKENS = 256;
    private static final String NO_CHAT_CONTEXT = "None.";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Set<String> STOP_WORDS = Set.of(
            "about", "after", "again", "also", "with", "without", "from", "that", "this", "there", "their",
            "have", "what", "when", "where", "which", "near", "how", "the", "you", "your", "lost", "found", "claim", "claimed", "item",
            "items", "report", "reported", "recent", "recently", "available", "availability", "please", "help",
            "pup", "lfrs", "office", "admin", "administrative", "student", "proof", "ownership", "last",
            "week", "today", "yesterday", "tomorrow", "around", "inside", "outside", "left");
    private static final Set<String> KNOWN_ITEM_TERMS = Set.of(
            "phone", "iphone", "samsung", "macbook", "laptop", "charger", "earbud", "headphone", "calculator",
            "usb", "watch", "id", "passport", "certificate", "form", "card", "schedule", "wallet", "key",
            "keys", "keychain", "umbrella", "bottle", "tumbler", "eyeglasses", "bag", "backpack", "tote",
            "sling", "sleeve", "book", "notebook", "manual", "journal", "basketball", "racket", "yoga",
            "goggles", "tennis", "hoodie", "jacket", "uniform", "coat", "shirt", "beanie");

    private final ItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String apiKey;
    private final String model;
    private final String baseUrl;

    @Autowired
    public AiService(ItemRepository itemRepository,
                     CategoryRepository categoryRepository,
                     ObjectMapper objectMapper,
                     @Value("${gemini.api.key:}") String apiKey,
                     @Value("${gemini.api.model:gemini-3.5-flash}") String model,
                     @Value("${gemini.api.base-url:https://generativelanguage.googleapis.com/v1beta/models}") String baseUrl) {
        this(itemRepository, categoryRepository, objectMapper, HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(8))
                .build(), apiKey, model, baseUrl);
    }

    AiService(ItemRepository itemRepository,
              CategoryRepository categoryRepository,
              ObjectMapper objectMapper,
              HttpClient httpClient,
              String apiKey,
              String model,
              String baseUrl) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.objectMapper = objectMapper;
        this.httpClient = httpClient;
        this.apiKey = apiKey;
        this.model = model;
        this.baseUrl = baseUrl;
    }

    public String chat(String message) {
        return chat(message, List.of());
    }

    public String chat(String message, List<String> recentMessages) {
        validateInput(message);
        Map<Integer, String> categoryNames = loadCategoryNames();
        String conversationContext = summarizeRecentMessages(recentMessages);
        
        ExtractedIntent extracted = extractIntent(message, conversationContext, categoryNames);
        ChatIntent intent;
        List<Item> candidates;
        if (extracted.itemType() == null && extracted.preferredStatus() == null && !extracted.isClaimGuidance()) {
            // Heuristic fallback for testing and parse error resilience
            intent = analyzeChatIntent(message, conversationContext, categoryNames);
            candidates = loadChatCandidatesLegacy(intent);
        } else {
            intent = mapToChatIntent(extracted, message);
            candidates = loadChatCandidates(extracted);
        }
        
        List<RankedItem> rankedItems = rankChatCandidates(candidates, intent, categoryNames);
        String prompt = buildChatPrompt(message, conversationContext, intent, rankedItems, categoryNames);
        Map<String, Object> request = buildTextRequest(prompt, "text/plain", null, CHAT_MAX_OUTPUT_TOKENS);
        return extractText(callGemini(request));
    }

    public ItemSearchCriteria parseSearch(String query) {
        validateInput(query);
        String prompt = buildSearchPrompt(query, loadCategoryNames());
        Map<String, Object> request = buildTextRequest(prompt, "application/json", buildSearchSchema(), SEARCH_MAX_OUTPUT_TOKENS);
        String text = extractText(callGemini(request));
        try {
            ItemSearchCriteria criteria = objectMapper.readValue(text, ItemSearchCriteria.class);
            return new ItemSearchCriteria(
                    blankToNull(criteria.keyword()),
                    normalizeStatus(criteria.status()),
                    criteria.categoryId(),
                    criteria.year(),
                    normalizeMonth(criteria.month()),
                    null);
        } catch (IOException e) {
            throw new ResponseStatusException(BAD_GATEWAY, "Gemini returned invalid search filters.", e);
        }
    }

    private ExtractedIntent extractIntent(String message, String conversationContext, Map<Integer, String> categoryNames) {
        if (apiKey == null || apiKey.isBlank()) {
            // Return empty fallback intent to avoid breaking flow when unconfigured (will trigger heuristic analysis)
            return new ExtractedIntent(null, null, List.of(), null, null, null, null, null, false, false);
        }
        String prompt = buildIntentPrompt(message, conversationContext, categoryNames);
        Map<String, Object> request = buildTextRequest(prompt, "application/json", buildIntentSchema(), 256);
        try {
            String jsonText = extractText(callGemini(request));
            JsonNode root = objectMapper.readTree(jsonText);
            
            String itemType = root.path("itemType").isNull() ? null : root.path("itemType").asText(null);
            String brandOrModel = root.path("brandOrModel").isNull() ? null : root.path("brandOrModel").asText(null);
            
            List<String> descriptors = new ArrayList<>();
            JsonNode descNode = root.path("descriptors");
            if (descNode.isArray()) {
                for (JsonNode node : descNode) {
                    if (!node.isNull() && !node.asText().isBlank()) {
                        descriptors.add(node.asText());
                    }
                }
            }
            
            String preferredStatus = root.path("preferredStatus").isNull() ? null : root.path("preferredStatus").asText(null);
            preferredStatus = normalizeStatus(preferredStatus);
            
            String locationHint = root.path("locationHint").isNull() ? null : root.path("locationHint").asText(null);
            
            Integer categoryId = root.path("categoryId").isNull() ? null : root.path("categoryId").asInt();
            if (categoryId != null && !categoryNames.containsKey(categoryId)) {
                categoryId = null;
            }
            
            Integer year = root.path("year").isNull() ? null : root.path("year").asInt();
            Integer month = root.path("month").isNull() ? null : root.path("month").asInt();
            month = normalizeMonth(month);
            
            Boolean isClaimGuidance = root.path("isClaimGuidance").asBoolean(false);
            Boolean isAvailabilityQuery = root.path("isAvailabilityQuery").asBoolean(false);
            
            return new ExtractedIntent(
                    itemType, brandOrModel, descriptors, preferredStatus, locationHint,
                    categoryId, year, month, isClaimGuidance, isAvailabilityQuery
            );
        } catch (Exception e) {
            return new ExtractedIntent(
                    null, null, List.of(), null, null, null, null, null, false, false
            );
        }
    }

    private ChatIntent mapToChatIntent(ExtractedIntent extracted, String message) {
        ChatFlow flow = ChatFlow.GENERAL_LFRS_HELP;
        if (Boolean.TRUE.equals(extracted.isClaimGuidance())) {
            flow = ChatFlow.CLAIM_HELP;
        } else if ("Found".equalsIgnoreCase(extracted.preferredStatus())) {
            flow = ChatFlow.LOST_ITEM;
        } else if ("Lost".equalsIgnoreCase(extracted.preferredStatus())) {
            flow = ChatFlow.FOUND_ITEM;
        } else if (Boolean.TRUE.equals(extracted.isAvailabilityQuery())) {
            flow = ChatFlow.LOST_ITEM;
        } else if (message.toLowerCase(Locale.ENGLISH).contains("lost")) {
            flow = ChatFlow.LOST_ITEM;
        } else if (message.toLowerCase(Locale.ENGLISH).contains("found")) {
            flow = ChatFlow.FOUND_ITEM;
        }

        List<String> keywords = new ArrayList<>();
        if (extracted.itemType() != null && !extracted.itemType().isBlank()) {
            keywords.add(normalizeKeyword(extracted.itemType()));
        }
        if (extracted.brandOrModel() != null && !extracted.brandOrModel().isBlank()) {
            keywords.addAll(Arrays.asList(extracted.brandOrModel().toLowerCase(Locale.ENGLISH).split("[^a-z0-9]+")));
        }
        if (extracted.descriptors() != null) {
            for (String desc : extracted.descriptors()) {
                if (desc != null && !desc.isBlank()) {
                    keywords.add(normalizeKeyword(desc));
                }
            }
        }
        if (extracted.locationHint() != null && !extracted.locationHint().isBlank()) {
            keywords.addAll(Arrays.asList(extracted.locationHint().toLowerCase(Locale.ENGLISH).split("[^a-z0-9]+")));
        }

        keywords = keywords.stream()
                .filter(w -> w != null && !w.isBlank() && !STOP_WORDS.contains(w))
                .distinct()
                .toList();

        boolean userLostItem = "Found".equalsIgnoreCase(extracted.preferredStatus()) 
                || message.toLowerCase(Locale.ENGLISH).contains("lost")
                || (flow == ChatFlow.CLAIM_HELP && !"Lost".equalsIgnoreCase(extracted.preferredStatus()));

        return new ChatIntent(
                flow,
                extracted.preferredStatus(),
                extracted.categoryId(),
                extracted.year(),
                extracted.month(),
                keywords,
                Boolean.TRUE.equals(extracted.isClaimGuidance()),
                userLostItem
        );
    }

    String buildChatPrompt(String message,
                           String conversationContext,
                           ChatIntent intent,
                           List<RankedItem> rankedItems,
                           Map<Integer, String> categoryNames) {
        return """
                You are the AI assistant for the Polytechnic University of the Philippines Lost and Found Retrieval System.
                Your job is to help users find likely matching lost/found reports and give claim/reporting guidance.
                Use only the ranked LFRS candidates and policy below. Do not invent available items.
                Do not expose private reporter data. Do not mark items as claimed, approve claims, or ask for sensitive credentials.

                Answer format:
                - Start with a direct conclusion in one sentence.
                - If there are likely matches, list up to 3 with item ID, title, status, location, date, confidence, and why it matches.
                - If the user lost an item, only Found candidates are claimable matches. Do not present Lost reports as available matches.
                - If the user found an item, Lost candidates are possible owner reports, not items the user can claim.
                - If there are no likely matches for a lost item, say no matching found report is visible and suggest checking or filing a report with the PUP Administrative Office.
                - If the user asks only about policy, answer the policy question and do not pretend that candidate items are matches.
                - Use 2 to 4 short paragraphs or bullets when useful, with enough detail to explain why a match is relevant and what the user should do next.
                - Keep the response actionable and avoid unnecessary filler.

                LFRS policy:
                - Lost item submissions must be logged through the PUP Administrative Office.
                - Found items should be surrendered directly to the PUP Administrative Office.
                - Only items with Found status can be claimed.
                - To claim a found item, visit the administration office with a student ID and proof of ownership.

                Interpreted user intent:
                %s

                Recent conversation context:
                %s

                Ranked LFRS candidates:
                %s

                User question:
                %s
                """.formatted(formatIntent(intent, categoryNames),
                conversationContext,
                formatRankedItems(rankedItems, categoryNames),
                message.trim());
    }

    String buildIntentPrompt(String message, String conversationContext, Map<Integer, String> categoryNames) {
        return """
                Analyze the user's message and recent conversation context in the Polytechnic University of the Philippines Lost and Found Retrieval System (LFRS).
                Extract the structured intent parameters as a JSON object matching the requested schema.

                Fields explanation:
                - itemType: The general category/type of the item (e.g., "phone", "backpack", "keys", "wallet", "umbrella"). If no item is mentioned, return null.
                - brandOrModel: The brand or model of the item (e.g., "iphone 15", "adidas", "samsung"). Otherwise null.
                - descriptors: Physical description traits, color, materials, condition (e.g., ["black", "leather", "cracked screen"]). If none, return empty array [].
                - preferredStatus: "Found" if the user lost/misplaced/is looking for an item (since they want to search found items), "Lost" if the user found/surrendered an item, or null if general/uncertain.
                - locationHint: Location where the event happened or where the item is (e.g., "gym", "canteen", "library"). Otherwise null.
                - categoryId: Best matching category ID from the list below, or null if uncertain.
                - year: 4-digit year, or null.
                - month: integer 1-12, or null.
                - isClaimGuidance: true if the user is asking how to claim, requirements to retrieve, or about claiming procedure. Otherwise false.
                - isAvailabilityQuery: true if they are checking if a specific item is available or has been turned in. Otherwise false.

                Existing categories:
                %s

                Current date: %s
                Recent conversation context:
                %s

                User message: %s
                """.formatted(formatCategories(categoryNames), LocalDate.now(), conversationContext, message.trim());
    }

    String buildSearchPrompt(String query, Map<Integer, String> categoryNames) {
        return """
                Convert the user's natural-language lost-and-found search into JSON filters for ItemSearchCriteria.
                Return only fields from this schema:
                keyword: a concise search phrase for the item description/title/location, or null.
                status: one of "Lost", "Found", "Claimed", or null.
                categoryId: one of the listed category ids, or null if uncertain.
                year: four-digit year, or null.
                month: integer 1-12, or null.
                reporterId: always null.

                Existing categories:
                %s

                Current date for relative date reasoning: %s.
                Query: %s
                """.formatted(formatCategories(categoryNames), java.time.LocalDate.now(), query.trim());
    }

    private void validateInput(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("AI input must not be blank.");
        }
    }

    private List<Item> loadChatCandidatesLegacy(ChatIntent intent) {
        ItemSearchCriteria criteria = new ItemSearchCriteria(
                null,
                intent.preferredStatus(),
                null,
                intent.year(),
                intent.month(),
                null);
        return itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT);
    }

    private List<Item> loadChatCandidates(ExtractedIntent intent) {
        List<Item> candidates = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();

        // 1. Brand or Model
        if (intent.brandOrModel() != null && !intent.brandOrModel().isBlank()) {
            ItemSearchCriteria criteria = new ItemSearchCriteria(
                    intent.brandOrModel(),
                    intent.preferredStatus(),
                    intent.categoryId(),
                    intent.year(),
                    intent.month(),
                    null);
            for (Item item : itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT)) {
                if (addedIds.add(item.getId())) {
                    candidates.add(item);
                }
            }
        }

        // 2. Item Type
        if (intent.itemType() != null && !intent.itemType().isBlank()) {
            ItemSearchCriteria criteria = new ItemSearchCriteria(
                    intent.itemType(),
                    intent.preferredStatus(),
                    intent.categoryId(),
                    intent.year(),
                    intent.month(),
                    null);
            for (Item item : itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT)) {
                if (addedIds.add(item.getId())) {
                    candidates.add(item);
                }
            }
        }

        // 3. Descriptors
        if (intent.descriptors() != null) {
            for (String desc : intent.descriptors()) {
                if (desc != null && !desc.isBlank()) {
                    ItemSearchCriteria criteria = new ItemSearchCriteria(
                            desc,
                            intent.preferredStatus(),
                            intent.categoryId(),
                            intent.year(),
                            intent.month(),
                            null);
                    for (Item item : itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT)) {
                        if (addedIds.add(item.getId())) {
                            candidates.add(item);
                        }
                    }
                }
            }
        }

        // 4. Fallback: general query
        if (candidates.size() < 10) {
            ItemSearchCriteria criteria = new ItemSearchCriteria(
                    null,
                    intent.preferredStatus(),
                    intent.categoryId(),
                    intent.year(),
                    intent.month(),
                    null);
            for (Item item : itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT)) {
                if (addedIds.add(item.getId())) {
                    candidates.add(item);
                }
            }
        }

        return candidates.stream().limit(CONTEXT_ITEM_LIMIT).toList();
    }

    private ChatIntent analyzeChatIntent(String message, String conversationContext, Map<Integer, String> categoryNames) {
        String normalized = message.toLowerCase(Locale.ENGLISH);
        String effectiveContext = NO_CHAT_CONTEXT.equals(conversationContext) ? "" : conversationContext;
        String combined = (effectiveContext + " " + normalized).toLowerCase(Locale.ENGLISH);
        boolean asksClaim = containsAny(normalized, "claim", "claiming", "claimed", "retrieve", "pickup", "pick up");
        boolean asksPolicy = containsAny(normalized, "how do i", "how to", "where do i", "what should i", "requirements", "process", "steps");
        boolean asksAvailability = containsAny(normalized, "is there", "are there", "do you have", "any reported", "available");
        boolean mentionsItem = inferCategoryId(combined, categoryNames) != null || containsKnownItemTerm(message);
        boolean userLost = containsAny(normalized, "i lost", "lost my", "lost a", "lost an", "lost the",
                "i misplaced", "misplaced my", "missing", "looking for")
                || containsAnyToken(normalized, "lost", "missing")
                || (containsAnyToken(normalized, "it", "this", "that") && containsAny(effectiveContext.toLowerCase(Locale.ENGLISH), "lost"));
        boolean userFound = containsAny(normalized, "i found", "found a", "found an", "found this", "turn in", "surrender");

        String preferredStatus = null;
        ChatFlow flow = ChatFlow.GENERAL_LFRS_HELP;
        if (asksClaim) {
            preferredStatus = "Found";
            flow = ChatFlow.CLAIM_HELP;
        } else if (userLost) {
            preferredStatus = "Found";
            flow = ChatFlow.LOST_ITEM;
        } else if (userFound) {
            preferredStatus = "Lost";
            flow = ChatFlow.FOUND_ITEM;
        } else if (asksAvailability) {
            preferredStatus = "Found";
            flow = ChatFlow.LOST_ITEM;
        } else if (!asksPolicy && mentionsItem) {
            preferredStatus = "Found";
            flow = ChatFlow.LOST_ITEM;
        } else if (normalized.contains("found")) {
            preferredStatus = "Found";
            flow = asksPolicy ? ChatFlow.GENERAL_LFRS_HELP : ChatFlow.LOST_ITEM;
        } else if (normalized.contains("lost")) {
            preferredStatus = "Lost";
            flow = asksPolicy ? ChatFlow.GENERAL_LFRS_HELP : ChatFlow.FOUND_ITEM;
        }

        Integer categoryId = inferCategoryId(combined, categoryNames);
        DateHint dateHint = inferDateHint(combined);
        List<String> keywords = keywords((effectiveContext + " " + message).trim());
        return new ChatIntent(flow, preferredStatus, categoryId, dateHint.year(), dateHint.month(), keywords, asksClaim, userLost);
    }

    private Integer inferCategoryId(String normalized, Map<Integer, String> categoryNames) {
        for (Map.Entry<Integer, String> entry : categoryNames.entrySet()) {
            String category = entry.getValue() == null ? "" : entry.getValue().toLowerCase(Locale.ENGLISH);
            if (!category.isBlank() && normalized.contains(category)) {
                return entry.getKey();
            }
        }
        if (containsAny(normalized, "phone", "iphone", "macbook", "laptop", "charger", "earbud", "headphone", "calculator", "usb", "watch")) {
            return categoryByName(categoryNames, "electronics");
        }
        if (containsAny(normalized, "id", "passport", "certificate", "form", "card", "schedule")) {
            return categoryByName(categoryNames, "documents");
        }
        if (containsAny(normalized, "wallet", "keys", "keychain", "umbrella", "bottle", "tumbler", "eyeglasses")) {
            return categoryByName(categoryNames, "personal");
        }
        if (containsAny(normalized, "bag", "backpack", "tote", "sling", "sleeve")) {
            return categoryByName(categoryNames, "bags");
        }
        if (containsAny(normalized, "book", "notebook", "manual", "journal")) {
            return categoryByName(categoryNames, "books");
        }
        if (containsAny(normalized, "basketball", "racket", "yoga", "goggles", "tennis")) {
            return categoryByName(categoryNames, "sports");
        }
        if (containsAny(normalized, "hoodie", "jacket", "uniform", "coat", "shirt", "beanie")) {
            return categoryByName(categoryNames, "clothing");
        }
        return null;
    }

    private Integer categoryByName(Map<Integer, String> categoryNames, String fragment) {
        return categoryNames.entrySet().stream()
                .filter(entry -> entry.getValue() != null && entry.getValue().toLowerCase(Locale.ENGLISH).contains(fragment))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    private DateHint inferDateHint(String normalized) {
        LocalDate today = LocalDate.now();
        if (normalized.contains("today")) {
            return new DateHint(today.getYear(), today.getMonthValue());
        }
        if (normalized.contains("yesterday")) {
            LocalDate yesterday = today.minusDays(1);
            return new DateHint(yesterday.getYear(), yesterday.getMonthValue());
        }
        if (normalized.contains("last week") || normalized.contains("this week")) {
            return new DateHint(today.getYear(), today.getMonthValue());
        }
        return new DateHint(null, null);
    }

    private List<String> keywords(String message) {
        String[] words = message.toLowerCase(Locale.ENGLISH).split("[^a-z0-9]+");
        List<String> keywords = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String word : words) {
            String normalized = normalizeKeyword(word);
            if (normalized.length() < 3 || STOP_WORDS.contains(normalized) || !seen.add(normalized)) {
                continue;
            }
            keywords.add(normalized);
        }
        return keywords;
    }

    private boolean containsKnownItemTerm(String message) {
        return keywords(message).stream().anyMatch(KNOWN_ITEM_TERMS::contains);
    }

    private String normalizeKeyword(String word) {
        if (word == null) {
            return "";
        }
        String normalized = word.toLowerCase(Locale.ENGLISH);
        if ("keys".equals(normalized)) {
            return normalized;
        }
        if ("iphones".equals(normalized)) {
            return "iphone";
        }
        if (normalized.endsWith("ies") && normalized.length() > 4) {
            return normalized.substring(0, normalized.length() - 3) + "y";
        }
        if (normalized.endsWith("es") && normalized.length() > 4) {
            String singular = normalized.substring(0, normalized.length() - 2);
            if (singular.endsWith("ch") || singular.endsWith("sh") || singular.endsWith("x") || singular.endsWith("s")) {
                return singular;
            }
        }
        if (normalized.endsWith("s") && normalized.length() > 3 && !normalized.endsWith("ss")) {
            return normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private List<RankedItem> rankChatCandidates(List<Item> items, ChatIntent intent, Map<Integer, String> categoryNames) {
        if (items == null || items.isEmpty() || intent.flow() == ChatFlow.GENERAL_LFRS_HELP) {
            return List.of();
        }
        return items.stream()
                .map(item -> rankItem(item, intent, categoryNames))
                .filter(ranked -> ranked.score() >= MIN_LIKELY_MATCH_SCORE)
                .sorted(Comparator.comparingInt(RankedItem::score).reversed()
                        .thenComparing(ranked -> ranked.item().getDateReported(), Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ranked -> ranked.item().getId(), Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(RANKED_CHAT_ITEM_LIMIT)
                .toList();
    }

    private RankedItem rankItem(Item item, ChatIntent intent, Map<Integer, String> categoryNames) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        String haystack = searchableText(item, categoryNames);
        Set<String> itemWords = Arrays.stream(haystack.split("[^a-z0-9]+"))
                .filter(word -> !word.isBlank())
                .collect(Collectors.toSet());

        for (String keyword : intent.keywords()) {
            if (itemWords.contains(keyword)) {
                score += 10;
                reasons.add(keyword);
            } else if (haystack.contains(keyword)) {
                score += 5;
                reasons.add(keyword);
            }
        }
        if (intent.preferredStatus() != null && intent.preferredStatus().equalsIgnoreCase(item.getStatus())) {
            score += 16;
            reasons.add("status=" + intent.preferredStatus());
        }
        if (intent.categoryId() != null && intent.categoryId().equals(item.getCategoryId())) {
            score += 14;
            reasons.add("same category");
        }
        if (containsLocationSignal(intent.keywords(), item)) {
            score += 8;
            reasons.add("location match");
        }
        if (intent.month() != null && item.getDateReported() != null && intent.month().equals(item.getDateReported().getMonthValue())) {
            score += 4;
            reasons.add("same month");
        }
        if (intent.year() != null && item.getDateReported() != null && intent.year().equals(item.getDateReported().getYear())) {
            score += 2;
        }
        return new RankedItem(item, score, confidence(score), reasons.stream().distinct().limit(5).toList());
    }

    private boolean containsLocationSignal(List<String> keywords, Item item) {
        if (keywords == null || keywords.isEmpty() || item == null || item.getLocation() == null) {
            return false;
        }
        String location = item.getLocation().toLowerCase(Locale.ENGLISH);
        return keywords.stream().anyMatch(location::contains);
    }

    private String confidence(int score) {
        if (score >= 44) {
            return "likely match";
        }
        if (score >= MIN_LIKELY_MATCH_SCORE) {
            return "possible match";
        }
        return "below threshold";
    }

    private String searchableText(Item item, Map<Integer, String> categoryNames) {
        return ("%s %s %s %s".formatted(
                item.getTitle(),
                item.getDescription(),
                item.getLocation(),
                categoryNames.get(item.getCategoryId()))).toLowerCase(Locale.ENGLISH);
    }

    private String formatIntent(ChatIntent intent, Map<Integer, String> categoryNames) {
        return "flow=%s, preferredStatus=%s, category=%s, year=%s, month=%s, keywords=%s, claimQuestion=%s, userLostItem=%s".formatted(
                intent.flow(),
                safe(intent.preferredStatus()),
                intent.categoryId() == null ? "unknown" : safe(categoryNames.getOrDefault(intent.categoryId(), String.valueOf(intent.categoryId()))),
                safe(intent.year()),
                safe(intent.month()),
                intent.keywords().isEmpty() ? "none" : String.join(", ", intent.keywords()),
                intent.claimQuestion(),
                intent.userLostItem());
    }

    private String formatRankedItems(List<RankedItem> rankedItems, Map<Integer, String> categoryNames) {
        if (rankedItems == null || rankedItems.isEmpty()) {
            return "No likely matching recent items were found by local retrieval.";
        }
        
        List<RankedItem> strongMatches = rankedItems.stream()
                .filter(r -> "likely match".equals(r.confidence()))
                .toList();
        List<RankedItem> weakMatches = rankedItems.stream()
                .filter(r -> "possible match".equals(r.confidence()))
                .toList();
                
        StringBuilder sb = new StringBuilder();
        if (!strongMatches.isEmpty()) {
            sb.append("LIKELY MATCHES (STRONG):\n");
            for (RankedItem ranked : strongMatches) {
                Item item = ranked.item();
                sb.append("- score=%d | confidence=%s | #%s | %s | %s | category=%s | location=%s | date=%s | reasons=%s | %s\n"
                    .formatted(
                        ranked.score(),
                        ranked.confidence(),
                        safe(item.getId()),
                        safe(item.getTitle()),
                        safe(item.getStatus()),
                        safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))),
                        safe(item.getLocation()),
                        item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER),
                        ranked.reasons().isEmpty() ? "general recent candidate" : String.join(", ", ranked.reasons()),
                        safe(item.getDescription())));
            }
        }
        if (!weakMatches.isEmpty()) {
            sb.append("POSSIBLE MATCHES (WEAK - user may need to refine search details):\n");
            for (RankedItem ranked : weakMatches) {
                Item item = ranked.item();
                sb.append("- score=%d | confidence=%s | #%s | %s | %s | category=%s | location=%s | date=%s | reasons=%s | %s\n"
                    .formatted(
                        ranked.score(),
                        ranked.confidence(),
                        safe(item.getId()),
                        safe(item.getTitle()),
                        safe(item.getStatus()),
                        safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))),
                        safe(item.getLocation()),
                        item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER),
                        ranked.reasons().isEmpty() ? "general recent candidate" : String.join(", ", ranked.reasons()),
                        safe(item.getDescription())));
            }
        }
        
        return sb.toString().trim();
    }

    private String summarizeRecentMessages(List<String> recentMessages) {
        if (recentMessages == null || recentMessages.isEmpty()) {
            return NO_CHAT_CONTEXT;
        }
        return recentMessages.stream()
                .filter(message -> message != null && !message.isBlank())
                .map(String::trim)
                .limit(6)
                .collect(Collectors.joining("\n"));
    }

    private boolean containsAny(String value, String... fragments) {
        for (String fragment : fragments) {
            if (value.contains(fragment)) {
                return true;
            }
        }
        return false;
    }

    private boolean containsAnyToken(String value, String... tokens) {
        Set<String> words = Set.of(value.split("[^a-z0-9]+"));
        for (String token : tokens) {
            if (words.contains(token)) {
                return true;
            }
        }
        return false;
    }

    private Map<Integer, String> loadCategoryNames() {
        List<Category> categories = categoryRepository.findAll();
        if (categories == null) {
            return Map.of();
        }
        return categories.stream()
                .filter(category -> category.getId() != null)
                .collect(Collectors.toMap(Category::getId, Category::getCategoryName, (first, _) -> first, LinkedHashMap::new));
    }

    private String formatItems(List<Item> items, Map<Integer, String> categoryNames) {
        if (items == null || items.isEmpty()) {
            return "No recent reported items are available.";
        }
        return items.stream()
                .limit(CONTEXT_ITEM_LIMIT)
                .map(item -> "- #%s | %s | %s | category=%s | location=%s | date=%s | %s".formatted(
                        safe(item.getId()),
                        safe(item.getTitle()),
                        safe(item.getStatus()),
                        safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))),
                        safe(item.getLocation()),
                        item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER),
                        safe(item.getDescription())))
                .collect(Collectors.joining("\n"));
    }

    private String formatCategories(Map<Integer, String> categoryNames) {
        if (categoryNames.isEmpty()) {
            return "No categories are available.";
        }
        return categoryNames.entrySet().stream()
                .map(entry -> "- %d: %s".formatted(entry.getKey(), entry.getValue()))
                .collect(Collectors.joining("\n"));
    }

    private Map<String, Object> buildTextRequest(String prompt, String responseMimeType, Map<String, Object> schema, int maxOutputTokens) {
        Map<String, Object> part = Map.of("text", prompt);
        Map<String, Object> content = Map.of("parts", List.of(part));
        Map<String, Object> generationConfig = new LinkedHashMap<>();
        generationConfig.put("temperature", 0.2);
        generationConfig.put("maxOutputTokens", maxOutputTokens);
        generationConfig.put("responseMimeType", responseMimeType);
        if (schema != null) {
            generationConfig.put("responseJsonSchema", schema);
        }
        return Map.of(
                "contents", List.of(content),
                "generationConfig", generationConfig);
    }

    private Map<String, Object> buildSearchSchema() {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("keyword", nullableType("string"));
        properties.put("status", nullableType("string"));
        properties.put("categoryId", nullableType("integer"));
        properties.put("year", nullableType("integer"));
        properties.put("month", nullableType("integer"));
        properties.put("reporterId", nullableType("integer"));

        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put("required", List.of("keyword", "status", "categoryId", "year", "month", "reporterId"));
        return schema;
    }

    private Map<String, Object> buildIntentSchema() {
        Map<String, Object> properties = new LinkedHashMap<>();
        properties.put("itemType", nullableType("string"));
        properties.put("brandOrModel", nullableType("string"));
        properties.put("descriptors", Map.of("type", "array", "items", Map.of("type", "string")));
        properties.put("preferredStatus", nullableType("string"));
        properties.put("locationHint", nullableType("string"));
        properties.put("categoryId", nullableType("integer"));
        properties.put("year", nullableType("integer"));
        properties.put("month", nullableType("integer"));
        properties.put("isClaimGuidance", Map.of("type", "boolean"));
        properties.put("isAvailabilityQuery", Map.of("type", "boolean"));

        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        schema.put("required", List.of(
                "itemType", "brandOrModel", "descriptors", "preferredStatus",
                "locationHint", "categoryId", "year", "month", "isClaimGuidance", "isAvailabilityQuery"
        ));
        return schema;
    }

    private Map<String, Object> nullableType(String type) {
        return Map.of("type", List.of(type, "null"));
    }

    protected JsonNode callGemini(Map<String, Object> requestBody) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ResponseStatusException(SERVICE_UNAVAILABLE, "Gemini API key is not configured.");
        }
        try {
            String body = objectMapper.writeValueAsString(requestBody);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("%s/%s:generateContent".formatted(baseUrl, model)))
                    .timeout(Duration.ofSeconds(20))
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(BAD_GATEWAY,
                        "Gemini API request failed with status %d: %s".formatted(
                                response.statusCode(), truncate(response.body())));
            }
            return objectMapper.readTree(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(BAD_GATEWAY, "Gemini API request was interrupted.", e);
        } catch (IOException e) {
            throw new ResponseStatusException(BAD_GATEWAY,
                    "Gemini API request failed: " + e.getClass().getSimpleName() + " - " + e.getMessage(), e);
        }
    }

    private String extractText(JsonNode response) {
        return Optional.ofNullable(response)
                .map(node -> node.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText(null))
                .filter(text -> !text.isBlank())
                .orElseThrow(() -> new ResponseStatusException(BAD_GATEWAY, "Gemini API returned an empty response."));
    }

    private String normalizeStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        return switch (status.trim().toLowerCase()) {
            case "lost" -> "Lost";
            case "found" -> "Found";
            case "claimed" -> "Claimed";
            default -> null;
        };
    }

    private Integer normalizeMonth(Integer month) {
        return month == null || month < 1 || month > 12 ? null : month;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String safe(Object value) {
        return value == null ? "unknown" : value.toString().replace('\n', ' ').trim();
    }

    private String truncate(String value) {
        if (value == null || value.isBlank()) {
            return "no response body";
        }
        String sanitized = value.replace('\n', ' ').replace('\r', ' ').trim();
        return sanitized.length() > 500 ? sanitized.substring(0, 500) + "..." : sanitized;
    }

    enum ChatFlow {
        LOST_ITEM,
        FOUND_ITEM,
        CLAIM_HELP,
        GENERAL_LFRS_HELP
    }

    record ChatIntent(ChatFlow flow,
                      String preferredStatus,
                      Integer categoryId,
                      Integer year,
                      Integer month,
                      List<String> keywords,
                      boolean claimQuestion,
                      boolean userLostItem) {
    }

    record DateHint(Integer year, Integer month) {
    }

    record RankedItem(Item item, int score, String confidence, List<String> reasons) {
    }

    public record ExtractedIntent(
            String itemType,
            String brandOrModel,
            List<String> descriptors,
            String preferredStatus,
            String locationHint,
            Integer categoryId,
            Integer year,
            Integer month,
            Boolean isClaimGuidance,
            Boolean isAvailabilityQuery
    ) {}
}

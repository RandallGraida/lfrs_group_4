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
import java.util.*;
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
    private static final int CHAT_MAX_OUTPUT_TOKENS = 1536;
    private static final int SEARCH_MAX_OUTPUT_TOKENS = 256;
    private static final String NO_CHAT_CONTEXT = "None.";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Set<String> STOP_WORDS = Set.of(
            "about", "after", "again", "also", "with", "without", "from", "that", "this", "there", "their",
            "have", "what", "when", "where", "which", "near", "how", "the", "you", "your", "lost", "found", "claim", "claimed", "item",
            "items", "report", "reported", "recent", "recently", "available", "availability", "please", "help",
            "pup", "lfrs", "office", "admin", "administrative", "student", "proof", "ownership", "last",
            "week", "today", "yesterday", "tomorrow", "around", "inside", "outside", "left");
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
        if (isBroadAvailabilityQuestion(message)) {
            return buildAvailableFoundItemsResponse(loadRecentFoundItems(), categoryNames);
        }
        if (isClaimProcessQuestion(message)) {
            return buildClaimGuidanceResponse();
        }
        String conversationContext = summarizeRecentMessages(recentMessages);

        ExtractedIntent extracted = extractIntent(message, conversationContext, categoryNames);
        ChatIntent intent = mapToChatIntent(extracted);
        List<Item> candidates = loadChatCandidates(extracted);

        List<RankedItem> rankedItems = rankChatCandidates(candidates, intent, extracted, categoryNames);
        return buildGroundedMatchResponse(intent, rankedItems, categoryNames);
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
                    null,
                    null);
        } catch (IOException e) {
            throw new ResponseStatusException(BAD_GATEWAY, "Gemini returned invalid search filters.", e);
        }
    }

    private ExtractedIntent extractIntent(String message, String conversationContext, Map<Integer, String> categoryNames) {
        String prompt = buildIntentPrompt(message, conversationContext, categoryNames);
        Map<String, Object> request = buildTextRequest(prompt, "application/json", buildIntentSchema(), 256);
        try {
            String jsonText = extractText(callGemini(request));
            JsonNode root = objectMapper.readTree(jsonText);

            String itemType = jsonTextOrNull(root, "itemType");
            String brandOrModel = jsonTextOrNull(root, "brandOrModel");
            List<String> descriptors = jsonStringList(root.path("descriptors"));
            String preferredStatus = normalizeStatus(jsonTextOrNull(root, "preferredStatus"));
            String locationHint = jsonTextOrNull(root, "locationHint");

            Integer categoryId = jsonIntegerOrNull(root, "categoryId");
            if (categoryId != null && !categoryNames.containsKey(categoryId)) {
                categoryId = null;
            }

            Integer year = jsonIntegerOrNull(root, "year");
            Integer month = jsonIntegerOrNull(root, "month");
            month = normalizeMonth(month);

            return new ExtractedIntent(
                    blankToNull(itemType), blankToNull(brandOrModel), descriptors, preferredStatus, blankToNull(locationHint),
                    categoryId, year, month, root.path("isClaimGuidance").asBoolean(false), root.path("isAvailabilityQuery").asBoolean(false)
            );
        } catch (Exception e) {
            return fallbackIntent(message);
        }
    }

    private ExtractedIntent fallbackIntent(String message) {
        List<String> keywords = fallbackKeywords(message);
        String normalized = normalizeMessage(message);
        String preferredStatus = null;
        if (normalized.contains("lost") || normalized.contains("misplaced") || normalized.contains("looking for")) {
            preferredStatus = "Found";
        } else if (normalized.contains("found") || normalized.contains("surrender")) {
            preferredStatus = "Lost";
        }

        boolean claimGuidance = isClaimProcessQuestion(message);
        String itemType = keywords.isEmpty() ? null : keywords.getFirst();
        List<String> descriptors = keywords.stream()
                .filter(keyword -> !keyword.equals(itemType))
                .toList();
        return new ExtractedIntent(
                itemType, null, descriptors, preferredStatus, null, null, null, null, claimGuidance, !keywords.isEmpty()
        );
    }

    private ChatIntent mapToChatIntent(ExtractedIntent extracted) {
        ChatFlow flow = ChatFlow.GENERAL_LFRS_HELP;
        boolean hasExtractedItemQuery = hasItemQuery(extracted, List.of());
        if (Boolean.TRUE.equals(extracted.isClaimGuidance())) {
            flow = ChatFlow.CLAIM_HELP;
        } else if ("Found".equalsIgnoreCase(extracted.preferredStatus())) {
            flow = ChatFlow.LOST_ITEM;
        } else if ("Lost".equalsIgnoreCase(extracted.preferredStatus())) {
            flow = ChatFlow.FOUND_ITEM;
        } else if (Boolean.TRUE.equals(extracted.isAvailabilityQuery()) || hasExtractedItemQuery) {
            flow = ChatFlow.LOST_ITEM;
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
                || (flow == ChatFlow.CLAIM_HELP && !"Lost".equalsIgnoreCase(extracted.preferredStatus()));

        return new ChatIntent(
                flow,
                extracted.preferredStatus(),
                extracted.categoryId(),
                extracted.year(),
                extracted.month(),
                keywords,
                Boolean.TRUE.equals(extracted.isClaimGuidance()),
                userLostItem,
                hasItemQuery(extracted, keywords)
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
                - Sound natural and helpful, like a staff assistant checking the records for the user.
                - Start with a direct result statement based only on the candidate list, such as "I found 2 possible matching records" or "I do not see a matching Found report right now."
                - Do not use vague quantity wording like "several entries", "some records", or "a few items" when candidates are listed; use the exact number you will show.
                - When ranked candidates are listed, the answer must include a "Matching records:" section after the intro. Do not stop after explaining Lost, Found, and Claimed statuses.
                - If there are likely matches, mention up to 3 with item ID, exact title, status, location, date, and a plain confidence phrase such as "strong match" or "possible match".
                - Format matches for users, not as database rows: avoid pipe-delimited text, Markdown bold, asterisks, and nested bullet lists. Use plain text labels on separate short lines like "Record #636 - Drawstring Gym Bag", "Status: Found", "Where: Engineering Building", and "Reported: 2026-03-27".
                - Separate records with a blank line. Keep each record compact: Record, Status, Where, Reported, Confidence, Details.
                - Put the most useful action/status cue first: Found means the user may ask the office about claiming it, Claimed means it is no longer available, and Lost means it is an owner report.
                - For each listed match, include the distinguishing details from the candidate description when available, so the user can tell records apart.
                - End with one clear next step, such as visiting the PUP Administrative Office with student ID and proof of ownership for Found matches.
                - Explain the reason in normal language. Do not mention numeric scores, ranking math, internal retrieval, or model analysis.
                - If the user lost an item, only Found candidates are claimable matches. Do not present Lost reports as available matches.
                - If the user found an item, Lost candidates are possible owner reports, not items the user can claim.
                - If the user asks for an item without saying lost or found, explain that all visible statuses were searched. Found items may be claimable, Lost items are owner reports, and Claimed items are not currently available.
                - If there are no likely matches for a lost item, say no matching found report is visible and suggest checking or filing a report with the PUP Administrative Office.
                - If the user asks only about policy, answer the policy question and do not pretend that candidate items are matches.
                - Use 2 to 4 short paragraphs or bullets when useful. Keep it concise, warm, and actionable.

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
                  For bare item-only availability queries such as "iphone" or "wallet", return null so the backend can search all statuses.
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
                """.formatted(formatCategories(categoryNames), LocalDate.now(), query.trim());
    }

    private void validateInput(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("AI input must not be blank.");
        }
    }

    private List<Item> loadChatCandidates(ExtractedIntent intent) {
        List<Item> candidates = new ArrayList<>();
        Set<Integer> addedIds = new HashSet<>();

        for (String query : candidateQueries(intent)) {
            ItemSearchCriteria criteria = new ItemSearchCriteria(
                    query,
                    intent.preferredStatus(),
                    intent.categoryId(),
                    intent.year(),
                    intent.month(),
                    null,
                    null);
            for (Item item : itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT)) {
                if (addedIds.add(item.getId())) {
                    candidates.add(item);
                }
            }
        }

        if (candidates.isEmpty()) {
            ItemSearchCriteria criteria = new ItemSearchCriteria(
                    null,
                    intent.preferredStatus(),
                    intent.categoryId(),
                    intent.year(),
                    intent.month(),
                    null,
                    null);
            for (Item item : itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT)) {
                if (addedIds.add(item.getId())) {
                    candidates.add(item);
                }
            }
        }

        return candidates.stream().limit(CONTEXT_ITEM_LIMIT).toList();
    }

    private List<Item> loadRecentFoundItems() {
        ItemSearchCriteria criteria = new ItemSearchCriteria(null, "Found", null, null, null, null, null);
        return itemRepository.searchWithFilters(criteria, 1, CONTEXT_ITEM_LIMIT).stream()
                .filter(item -> "Found".equalsIgnoreCase(item.getStatus()))
                .sorted(Comparator.comparing(Item::getDateReported, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(Item::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(3)
                .toList();
    }

    private boolean isBroadAvailabilityQuestion(String message) {
        String normalized = normalizeMessage(message);
        if (normalized.isBlank()) {
            return false;
        }
        boolean asksAvailability = normalized.contains("available")
                || normalized.contains("claimable")
                || normalized.contains("may be claimed")
                || normalized.contains("can be claimed");
        boolean asksFoundInventory = normalized.contains("found item")
                || normalized.contains("found items")
                || normalized.contains("reported items")
                || normalized.contains("available items")
                || normalized.contains("claimable items")
                || normalized.contains("items that may be claimed");
        return asksAvailability && asksFoundInventory && !hasSpecificAvailabilityKeyword(normalized);
    }

    private boolean hasSpecificAvailabilityKeyword(String normalizedMessage) {
        Set<String> broadWords = Set.of(
                "show", "list", "available", "availability", "claimable", "claimed", "claim", "claims",
                "found", "item", "items", "that", "may", "can", "could", "recent", "recently",
                "reported", "visible", "pup", "lfrs", "please", "are", "be");
        return Arrays.stream(normalizedMessage.split("[^a-z0-9]+"))
                .map(this::normalizeKeyword)
                .filter(word -> word.length() >= 3)
                .filter(word -> !STOP_WORDS.contains(word))
                .anyMatch(word -> !broadWords.contains(word));
    }

    private boolean isClaimProcessQuestion(String message) {
        String normalized = normalizeMessage(message);
        if (normalized.isBlank()) {
            return false;
        }
        boolean asksHow = normalized.contains("how do i")
                || normalized.contains("how to")
                || normalized.contains("steps")
                || normalized.contains("process")
                || normalized.contains("requirements")
                || normalized.contains("requirement");
        return asksHow && normalized.contains("claim");
    }

    private String normalizeMessage(String message) {
        return message == null ? "" : message.toLowerCase(Locale.ENGLISH).replaceAll("\\s+", " ").trim();
    }

    private List<String> candidateQueries(ExtractedIntent intent) {
        List<String> queries = new ArrayList<>();
        addQuery(queries, intent.brandOrModel());
        addQuery(queries, intent.itemType());
        addQuery(queries, intent.locationHint());
        if (intent.descriptors() != null) {
            intent.descriptors().forEach(descriptor -> addQuery(queries, descriptor));
        }
        return queries.stream().distinct().toList();
    }

    private void addQuery(List<String> queries, String value) {
        String normalized = blankToNull(value);
        if (normalized != null) {
            queries.add(normalized);
        }
    }

    private List<String> fallbackKeywords(String message) {
        if (message == null || message.isBlank()) {
            return List.of();
        }
        return Arrays.stream(message.toLowerCase(Locale.ENGLISH).split("[^a-z0-9]+"))
                .map(this::normalizeKeyword)
                .filter(word -> word.length() >= 3 && !STOP_WORDS.contains(word))
                .distinct()
                .limit(6)
                .toList();
    }

    private boolean hasItemQuery(ExtractedIntent extracted, List<String> keywords) {
        return blankToNull(extracted.itemType()) != null
                || blankToNull(extracted.brandOrModel()) != null
                || (extracted.descriptors() != null && !extracted.descriptors().isEmpty())
                || (keywords != null && !keywords.isEmpty());
    }

    private String normalizeKeyword(String word) {
        if (word == null) {
            return "";
        }
        String normalized = word.toLowerCase(Locale.ENGLISH).trim();
        if (normalized.endsWith("s") && normalized.length() > 3 && !normalized.endsWith("ss")) {
            return normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private List<RankedItem> rankChatCandidates(List<Item> items, ChatIntent intent, ExtractedIntent extracted, Map<Integer, String> categoryNames) {
        if (items == null || items.isEmpty() || intent.flow() == ChatFlow.GENERAL_LFRS_HELP) {
            return List.of();
        }
        return items.stream()
                .map(item -> rankItem(item, intent, extracted, categoryNames))
                .filter(ranked -> ranked.score() >= MIN_LIKELY_MATCH_SCORE)
                .sorted(Comparator.comparingInt(RankedItem::score).reversed()
                        .thenComparing(ranked -> ranked.item().getDateReported(), Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ranked -> ranked.item().getId(), Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(RANKED_CHAT_ITEM_LIMIT)
                .toList();
    }

    private RankedItem rankItem(Item item, ChatIntent intent, ExtractedIntent extracted, Map<Integer, String> categoryNames) {
        int score = 0;
        List<String> reasons = new ArrayList<>();
        String haystack = searchableText(item, categoryNames);
        Set<String> itemWords = Arrays.stream(haystack.split("[^a-z0-9]+"))
                .filter(word -> !word.isBlank())
                .collect(Collectors.toSet());

        // 1. Core Item Type Match (High Priority)
        if (extracted != null && extracted.itemType() != null && !extracted.itemType().isBlank()) {
            String itemTypeLower = extracted.itemType().toLowerCase(Locale.ENGLISH);
            String itemTypeNorm = normalizeKeyword(extracted.itemType());
            if (itemWords.contains(itemTypeNorm) || itemWords.contains(itemTypeLower)) {
                score += 10;
                reasons.add(itemTypeLower);
            } else if (haystack.contains(itemTypeNorm) || haystack.contains(itemTypeLower)) {
                score += 5;
                reasons.add(itemTypeLower);
            }
        }

        // 2. Brand or Model Match (High Priority)
        if (extracted != null && extracted.brandOrModel() != null && !extracted.brandOrModel().isBlank()) {
            String brandNorm = extracted.brandOrModel().toLowerCase(Locale.ENGLISH);
            if (itemWords.contains(brandNorm) || haystack.contains(brandNorm)) {
                score += 10;
                reasons.add(brandNorm);
            }
        }

        // 3. Keyword/Token matching (general keywords mapped from chat intent)
        for (String keyword : intent.keywords()) {
            // Avoid duplicate scoring if it was already scored as itemType/brand
            if (extracted != null) {
                if (keyword.equalsIgnoreCase(extracted.itemType()) || keyword.equalsIgnoreCase(extracted.brandOrModel())) {
                    continue;
                }
            }
            if (itemWords.contains(keyword)) {
                score += 10;
                reasons.add(keyword);
            } else if (haystack.contains(keyword)) {
                score += 5;
                reasons.add(keyword);
            }
        }

        // 4. Status Match
        if (intent.preferredStatus() != null && intent.preferredStatus().equalsIgnoreCase(item.getStatus())) {
            score += 16;
            reasons.add("status=" + intent.preferredStatus());
        } else if (intent.preferredStatus() == null && intent.hasItemQuery()) {
            score += 8;
            reasons.add("all statuses searched");
        }

        // 5. Category Match
        if (intent.categoryId() != null && intent.categoryId().equals(item.getCategoryId())) {
            score += 14;
            reasons.add("same category");
        }

        // 6. Location Match
        if (extracted != null && extracted.locationHint() != null && !extracted.locationHint().isBlank()) {
            String locNorm = extracted.locationHint().toLowerCase(Locale.ENGLISH);
            if (item.getLocation() != null && item.getLocation().toLowerCase(Locale.ENGLISH).contains(locNorm)) {
                score += 12;
                reasons.add("location=" + extracted.locationHint());
            }
        } else if (containsLocationSignal(intent.keywords(), item)) {
            score += 8;
            reasons.add("location match");
        }

        // 7. Date Match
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
        return "flow=%s, preferredStatus=%s, category=%s, year=%s, month=%s, keywords=%s, claimQuestion=%s, userLostItem=%s, allStatusItemQuery=%s".formatted(
                intent.flow(),
                safe(intent.preferredStatus()),
                intent.categoryId() == null ? "unknown" : safe(categoryNames.getOrDefault(intent.categoryId(), String.valueOf(intent.categoryId()))),
                safe(intent.year()),
                safe(intent.month()),
                intent.keywords().isEmpty() ? "none" : String.join(", ", intent.keywords()),
                intent.claimQuestion(),
                intent.userLostItem(),
                intent.hasItemQuery() && intent.preferredStatus() == null);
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
            sb.append("Strong matches:\n");
            for (RankedItem ranked : strongMatches) {
                Item item = ranked.item();
                sb.append("- #%s | %s | %s | category=%s | location=%s | date=%s | match=%s | why=%s | %s\n"
                    .formatted(
                        safe(item.getId()),
                        safe(item.getTitle()),
                        safe(item.getStatus()),
                        safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))),
                        safe(item.getLocation()),
                        item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER),
                        ranked.confidence(),
                        ranked.reasons().isEmpty() ? "general recent candidate" : String.join(", ", ranked.reasons()),
                        safe(item.getDescription())));
            }
        }
        if (!weakMatches.isEmpty()) {
            sb.append("Possible matches:\n");
            for (RankedItem ranked : weakMatches) {
                Item item = ranked.item();
                sb.append("- #%s | %s | %s | category=%s | location=%s | date=%s | match=%s | why=%s | %s\n"
                    .formatted(
                        safe(item.getId()),
                        safe(item.getTitle()),
                        safe(item.getStatus()),
                        safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))),
                        safe(item.getLocation()),
                        item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER),
                        ranked.confidence(),
                        ranked.reasons().isEmpty() ? "general recent candidate" : String.join(", ", ranked.reasons()),
                        safe(item.getDescription())));
            }
        }
        
        return sb.toString().trim();
    }

    private String buildGroundedMatchResponse(ChatIntent intent, List<RankedItem> rankedItems, Map<Integer, String> categoryNames) {
        String fallbackIntro = "I checked the LFRS records I can access.";
        if (rankedItems == null || rankedItems.isEmpty()) {
            if (intent.preferredStatus() == null && intent.hasItemQuery()) {
                return fallbackIntro + " I do not see a matching Lost, Found, or Claimed report right now. You may check again later or file a report with the PUP Administrative Office.";
            }
            if ("Found".equalsIgnoreCase(intent.preferredStatus())) {
                return fallbackIntro + " I do not see a matching Found report right now. You may check again later or file a lost-item report with the PUP Administrative Office.";
            }
            if ("Lost".equalsIgnoreCase(intent.preferredStatus())) {
                return fallbackIntro + " I do not see a matching Lost owner report right now. Please surrender found items to the PUP Administrative Office.";
            }
            return fallbackIntro + " I could not find a matching report right now. Please try again later or contact the PUP Administrative Office.";
        }

        StringBuilder response = new StringBuilder(fallbackIntro);
        if (intent.preferredStatus() == null && intent.hasItemQuery()) {
            response.append(" Here are the closest records I found across all statuses. Found items may be claimable, Lost items are owner reports, and Claimed items are not currently available.");
        } else if ("Found".equalsIgnoreCase(intent.preferredStatus())) {
            response.append(" These Found records are the closest matches and may be claimable.");
        } else if ("Lost".equalsIgnoreCase(intent.preferredStatus())) {
            response.append(" These Lost records may be owner reports, not claimable inventory.");
        }
        response.append("\n\n");

        response.append("Matching records:\n\n");

        rankedItems.stream().limit(3).forEach(ranked -> {
            Item item = ranked.item();
            response.append("Record #")
                    .append(safe(item.getId()))
                    .append(" - ")
                    .append(safe(item.getTitle()))
                    .append("\nStatus: ")
                    .append(safe(item.getStatus()))
                    .append("\nCategory: ")
                    .append(safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))))
                    .append("\nWhere: ")
                    .append(safe(item.getLocation()))
                    .append("\nReported: ")
                    .append(item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER))
                    .append("\nConfidence: ")
                    .append(ranked.confidence())
                    .append("\nDetails: ")
                    .append(safe(item.getDescription()))
                    .append("\n\n");
        });
        response.append("\nTo claim a Found item, visit the administration office with a student ID and proof of ownership.");
        return response.toString();
    }

    private String buildAvailableFoundItemsResponse(List<Item> foundItems, Map<Integer, String> categoryNames) {
        if (foundItems == null || foundItems.isEmpty()) {
            return "I checked the LFRS records I can access. No claimable Found items are visible right now.\n\n"
                    + "Only items with Found status can be claimed. Claimed items are no longer available, and Lost reports are owner reports rather than claimable inventory.";
        }

        StringBuilder response = new StringBuilder("I found ")
                .append(foundItems.size())
                .append(foundItems.size() == 1 ? " Found item" : " Found items")
                .append(" that may be claimable.\n\nMatching records:\n\n");

        foundItems.forEach(item -> response.append("Record #")
                .append(safe(item.getId()))
                .append(" - ")
                .append(safe(item.getTitle()))
                .append("\nStatus: ")
                .append(safe(item.getStatus()))
                .append("\nCategory: ")
                .append(safe(categoryNames.getOrDefault(item.getCategoryId(), String.valueOf(item.getCategoryId()))))
                .append("\nWhere: ")
                .append(safe(item.getLocation()))
                .append("\nReported: ")
                .append(item.getDateReported() == null ? "unknown" : item.getDateReported().format(DATE_FORMATTER))
                .append("\nDetails: ")
                .append(safe(item.getDescription()))
                .append("\n\n"));

        response.append("To claim a Found item, visit the PUP Administrative Office with your student ID and proof of ownership.");
        return response.toString();
    }

    private String buildClaimGuidanceResponse() {
        return "Only items with Found status can be claimed. Claimed items are no longer available, and Lost reports are owner reports rather than claimable inventory.\n\n"
                + "To claim a Found item, visit the PUP Administrative Office. Bring your student ID and proof of ownership, such as a clear description, identifying marks, photos, receipts, or other details that show the item is yours.";
    }

    private boolean isGeminiQuotaException(ResponseStatusException exception) {
        String reason = exception.getReason();
        if (reason == null) {
            return false;
        }
        String normalized = reason.toLowerCase(Locale.ENGLISH);
        return normalized.contains("status 429")
                || normalized.contains("quota")
                || normalized.contains("resource_exhausted")
                || normalized.contains("rate-limit")
                || normalized.contains("rate limit");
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

        boolean interactiveChatIntent = isInteractiveChatIntentRequest(requestBody);
        int maxRetries = interactiveChatIntent ? 0 : 3;
        Duration requestTimeout = interactiveChatIntent ? Duration.ofSeconds(6) : Duration.ofSeconds(20);
        long backoffMs = 1500; // start with 1.5 seconds backoff to handle quota recovery

        for (int attempt = 1; attempt <= maxRetries + 1; attempt++) {
            try {
                String body = objectMapper.writeValueAsString(requestBody);
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("%s/%s:generateContent".formatted(baseUrl, model)))
                        .timeout(requestTimeout)
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", apiKey)
                        .POST(HttpRequest.BodyPublishers.ofString(body))
                        .build();
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                
                if (response.statusCode() == 429 || response.statusCode() == 503) {
                    if (attempt <= maxRetries) {
                        Thread.sleep(backoffMs);
                        backoffMs *= 2; // exponential backoff
                        continue;
                    }
                }
                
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
                if (attempt <= maxRetries) {
                    try {
                        Thread.sleep(backoffMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new ResponseStatusException(BAD_GATEWAY, "Gemini API request was interrupted.", ie);
                    }
                    backoffMs *= 2;
                    continue;
                }
                throw new ResponseStatusException(BAD_GATEWAY,
                        "Gemini API request failed: " + e.getClass().getSimpleName() + " - " + e.getMessage(), e);
            }
        }
        throw new ResponseStatusException(BAD_GATEWAY, "Gemini API request failed after retries.");
    }

    private boolean isInteractiveChatIntentRequest(Map<String, Object> requestBody) {
        Object contentsObject = requestBody.get("contents");
        if (!(contentsObject instanceof List<?> contents) || contents.isEmpty()) {
            return false;
        }
        Object contentObject = contents.getFirst();
        if (!(contentObject instanceof Map<?, ?> content)) {
            return false;
        }
        Object partsObject = content.get("parts");
        if (!(partsObject instanceof List<?> parts) || parts.isEmpty()) {
            return false;
        }
        Object partObject = parts.getFirst();
        if (!(partObject instanceof Map<?, ?> part)) {
            return false;
        }
        Object textObject = part.get("text");
        return textObject instanceof String text
                && text.contains("Analyze the user's message and recent conversation context");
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

    private String jsonTextOrNull(JsonNode root, String fieldName) {
        JsonNode node = root.path(fieldName);
        if (node.isMissingNode() || node.isNull() || !node.isTextual()) {
            return null;
        }
        return node.asText();
    }

    private Integer jsonIntegerOrNull(JsonNode root, String fieldName) {
        JsonNode node = root.path(fieldName);
        if (node.isMissingNode() || node.isNull() || !node.canConvertToInt()) {
            return null;
        }
        return node.asInt();
    }

    private List<String> jsonStringList(JsonNode node) {
        if (!node.isArray()) {
            return List.of();
        }
        List<String> values = new ArrayList<>();
        for (JsonNode value : node) {
            if (value.isTextual()) {
                String normalized = blankToNull(value.asText());
                if (normalized != null) {
                    values.add(normalized);
                }
            }
        }
        return values;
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
                      boolean userLostItem,
                      boolean hasItemQuery) {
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

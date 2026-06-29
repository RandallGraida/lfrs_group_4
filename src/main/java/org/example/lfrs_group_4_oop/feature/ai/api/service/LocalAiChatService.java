package org.example.lfrs_group_4_oop.feature.ai.api.service;

import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.example.lfrs_group_4_oop.feature.ai.api.support.ChatAssistantEngine;
import org.example.lfrs_group_4_oop.feature.ai.api.support.LlamaEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Local-only assistant used when the JavaFX client is running without backend access.
 */
@Service
public class LocalAiChatService {

    private final ItemRepository itemRepository;
    private final ChatAssistantEngine assistantEngine;
    private final LlamaEngine llamaEngine;

    @Autowired
    public LocalAiChatService(ItemRepository itemRepository) {
        this(itemRepository, new ChatAssistantEngine(), new LlamaEngine(""));
    }

    LocalAiChatService(ItemRepository itemRepository, ChatAssistantEngine assistantEngine, LlamaEngine llamaEngine) {
        this.itemRepository = itemRepository;
        this.assistantEngine = assistantEngine;
        this.llamaEngine = llamaEngine;
    }

    public String chat(String userInput) {
        List<Item> items = itemRepository == null ? List.of() : itemRepository.findAll();
        List<Item> matches = assistantEngine.searchDatabasePossibilities(userInput, items, 0.25);
        matches.sort((itemA, itemB) -> {
            double scoreA = assistantEngine.calculateSemanticSimilarity(userInput, itemText(itemA));
            double scoreB = assistantEngine.calculateSemanticSimilarity(userInput, itemText(itemB));
            return Double.compare(scoreB, scoreA);
        });

        String localResponse = llamaEngine.generateNaturalResponse(userInput, matches);
        if (isEngineError(localResponse)) {
            return buildDeterministicResponse(matches);
        }
        return localResponse;
    }

    public boolean isItemInquiry(String userInput) {
        return llamaEngine.detectIntent(userInput);
    }

    public List<Item> findMatches(String userInput) {
        List<Item> items = itemRepository == null ? List.of() : itemRepository.findAll();
        return assistantEngine.searchDatabasePossibilities(userInput, items, 0.25);
    }

    private boolean isEngineError(String response) {
        return response == null || response.isBlank() || response.contains("[Engine Error]");
    }

    private String buildDeterministicResponse(List<Item> matches) {
        if (matches == null || matches.isEmpty()) {
            return "Local assistant is available, but I could not find matching local records.";
        }

        return matches.stream()
                .limit(5)
                .map(item -> String.format(
                        "Record: %s%nStatus: %s%nWhere: %s%nDetails: %s",
                        safe(item.getTitle()),
                        safe(item.getStatus()),
                        safe(item.getLocation()),
                        safe(item.getDescription())))
                .collect(Collectors.joining("%n%n".formatted(), "Matching local records:%n%n".formatted(), ""));
    }

    private String itemText(Item item) {
        if (item == null) {
            return "";
        }
        return safe(item.getTitle()) + " " + safe(item.getDescription()) + " " + safe(item.getLocation());
    }

    private String safe(String value) {
        return value == null || value.isBlank() ? "Not specified" : value;
    }
}

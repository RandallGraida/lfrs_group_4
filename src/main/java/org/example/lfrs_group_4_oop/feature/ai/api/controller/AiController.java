package org.example.lfrs_group_4_oop.feature.ai.api.controller;
import org.example.lfrs_group_4_oop.feature.ai.api.service.AiService;

import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiChatRequest;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiChatResponse;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiParseSearchRequest;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * REST endpoints for Gemini-backed LFRS AI features.
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponse> chat(@RequestBody AiChatRequest request) {
        if (request == null || request.message() == null || request.message().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(new AiChatResponse(aiService.chat(request.message(), request.recentMessages())));
    }

    @PostMapping("/parse-search")
    public ResponseEntity<ItemSearchCriteria> parseSearch(@RequestBody AiParseSearchRequest request) {
        if (request == null || request.query() == null || request.query().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(aiService.parseSearch(request.query()));
    }

    @org.springframework.web.bind.annotation.ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException exception) {
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }
}

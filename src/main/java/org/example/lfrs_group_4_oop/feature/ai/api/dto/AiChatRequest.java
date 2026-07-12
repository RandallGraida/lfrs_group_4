package org.example.lfrs_group_4_oop.feature.ai.api.dto;

import java.util.List;

/**
 * Request body for AI chat interactions.
 */
public record AiChatRequest(String message, List<RecentMessageDto> recentMessages) {
    public AiChatRequest(String message) {
        this(message, List.of());
    }
}

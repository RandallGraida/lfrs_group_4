package org.example.lfrs_group_4_oop.feature.ai.api.dto;

/**
 * Response body for AI chat interactions.
 */
public record AiChatResponse(String response, String reply) {
    public AiChatResponse(String response) {
        this(response, response);
    }
}

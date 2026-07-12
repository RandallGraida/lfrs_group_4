package org.example.lfrs_group_4_oop.feature.ai.api.dto;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.io.IOException;

/**
 * Represent a chat message in the recent history payload.
 * Supports deserializing from either a simple string or a structured object.
 */
@JsonDeserialize(using = RecentMessageDto.Deserializer.class)
public record RecentMessageDto(String role, String content) {

    // Jackson delegating creator constructor for single String deserialization
    public RecentMessageDto(String value) {
        this(parseRole(value), parseContent(value));
    }

    private static String parseRole(String value) {
        if (value == null) return null;
        if (value.startsWith("User: ")) return "user";
        if (value.startsWith("Assistant: ")) return "model";
        return null;
    }

    private static String parseContent(String value) {
        if (value == null) return null;
        if (value.startsWith("User: ")) return value.substring(6);
        if (value.startsWith("Assistant: ")) return value.substring(11);
        return value;
    }

    public static class Deserializer extends JsonDeserializer<RecentMessageDto> {
        @Override
        public RecentMessageDto deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.readValueAsTree();
            if (node.isTextual()) {
                return new RecentMessageDto(node.asText());
            } else if (node.isObject()) {
                String role = node.has("role") ? node.get("role").asText() : null;
                String content = node.has("content") ? node.get("content").asText() : null;
                return new RecentMessageDto(role, content);
            }
            return null;
        }
    }
}

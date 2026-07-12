package org.example.lfrs_group_4_oop.feature.ai.api.controller;
import org.example.lfrs_group_4_oop.feature.ai.api.service.AiService;

import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiChatRequest;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiChatResponse;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.AiParseSearchRequest;
import org.example.lfrs_group_4_oop.feature.ai.api.dto.RecentMessageDto;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemSearchCriteria;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

class AiControllerTest {

    @Test
    void chatReturnsAssistantResponse() {
        AiService aiService = mock(AiService.class);
        when(aiService.chat(eq("hello"), eq(java.util.List.of()))).thenReturn("Hi from LFRS.");
        AiController controller = new AiController(aiService);

        ResponseEntity<AiChatResponse> response = controller.chat(new AiChatRequest("hello"));

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getBody());
        assertEquals("Hi from LFRS.", response.getBody().response());
    }

    @Test
    void chatAcceptsOptionalRecentMessages() {
        AiService aiService = mock(AiService.class);
        java.util.List<RecentMessageDto> recentMessages = java.util.List.of(
                new RecentMessageDto("user", "I lost a black backpack."));
        java.util.List<String> expectedStringMessages = java.util.List.of("User: I lost a black backpack.");
        when(aiService.chat(eq("Was it found in the library?"), eq(expectedStringMessages))).thenReturn("A found backpack may match.");
        AiController controller = new AiController(aiService);

        ResponseEntity<AiChatResponse> response = controller.chat(
                new AiChatRequest("Was it found in the library?", recentMessages));

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertNotNull(response.getBody());
        assertEquals("A found backpack may match.", response.getBody().response());
        verify(aiService).chat("Was it found in the library?", expectedStringMessages);
    }

    @Test
    void parseSearchReturnsCriteria() {
        AiService aiService = mock(AiService.class);
        ItemSearchCriteria criteria = new ItemSearchCriteria("keys", "Lost", 1, 2026, 6, null, null);
        when(aiService.parseSearch("lost keys")).thenReturn(criteria);
        AiController controller = new AiController(aiService);

        ResponseEntity<ItemSearchCriteria> response = controller.parseSearch(new AiParseSearchRequest("lost keys"));

        assertTrue(response.getStatusCode().is2xxSuccessful());
        assertEquals(criteria, response.getBody());
    }

    @Test
    void blankInputsReturnBadRequest() {
        AiController controller = new AiController(mock(AiService.class));

        assertEquals(400, controller.chat(new AiChatRequest(" ")).getStatusCode().value());
        assertEquals(400, controller.parseSearch(new AiParseSearchRequest(" ")).getStatusCode().value());
    }

    @Test
    void responseStatusExceptionsMapToTheirStatus() {
        AiController controller = new AiController(mock(AiService.class));

        ResponseEntity<String> response = controller.handleResponseStatus(
                new ResponseStatusException(SERVICE_UNAVAILABLE, "Gemini API key is not configured."));

        assertEquals(503, response.getStatusCode().value());
        assertEquals("Gemini API key is not configured.", response.getBody());
    }
}

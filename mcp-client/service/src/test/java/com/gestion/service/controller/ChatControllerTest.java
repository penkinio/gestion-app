package com.gestion.service.controller;

import com.gestion.service.service.ChatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatControllerTest {

    @Mock
    private ChatService chatService;

    @InjectMocks
    private ChatController chatController;

    @Test
    void chat_ShouldReturnResponse_WhenValidRequest() {
        // Arrange
        String sessionId = UUID.randomUUID().toString();
        String message = "Hello";
        String response = "Hi there!";

        when(chatService.chat(anyString(), eq(message))).thenReturn(response);

        // Act
        ResponseEntity<Map<String, Object>> result = chatController.chat(Map.of("message", message), sessionId);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(sessionId, result.getBody().get("sessionId"));
        assertEquals(response, result.getBody().get("response"));
    }

    @Test
    void chat_ShouldReturnBadRequest_WhenMessageIsMissing() {
        // Act
        ResponseEntity<Map<String, Object>> result = chatController.chat(Map.of(), null);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("Le champ 'message' est requis", result.getBody().get("error"));
    }

    @Test
    void chatStream_ShouldReturnFlux_WhenValidRequest() {
        // Arrange
        String message = "Hello";
        Flux<String> responseFlux = Flux.just("Hi", " there");

        when(chatService.createSession()).thenReturn("new-session");
        when(chatService.chatStream(anyString(), eq(message))).thenReturn(responseFlux);

        // Act
        Flux<String> result = chatController.chatStream(Map.of("message", message), null);

        // Assert
        assertNotNull(result);
        assertEquals(responseFlux, result);
    }

    @Test
    void chatWithDomain_ShouldReturnResponse_WhenValidRequest() {
        // Arrange
        String domain = "abonnement";
        String message = "Show plans";
        String response = "Available plans are...";

        when(chatService.createSession()).thenReturn("new-session");
        when(chatService.chatWithDomain(anyString(), eq(message), eq(domain))).thenReturn(response);

        // Act
        ResponseEntity<Map<String, Object>> result = chatController.chatWithDomain(domain, Map.of("message", message), null);

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(domain, result.getBody().get("domain"));
        assertEquals(response, result.getBody().get("response"));
    }

    @Test
    void createSession_ShouldReturnNewSessionId() {
        // Arrange
        String newSessionId = UUID.randomUUID().toString();
        when(chatService.createSession()).thenReturn(newSessionId);

        // Act
        ResponseEntity<Map<String, String>> result = chatController.createSession();

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(newSessionId, result.getBody().get("sessionId"));
    }

    @Test
    void health_ShouldReturnUpStatus() {
        // Act
        ResponseEntity<Map<String, Object>> result = chatController.health();

        // Assert
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("UP", result.getBody().get("status"));
        assertEquals("mcp-client", result.getBody().get("service"));
    }
}

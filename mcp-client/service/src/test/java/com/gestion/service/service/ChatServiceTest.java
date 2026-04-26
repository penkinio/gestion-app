package com.gestion.service.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import reactor.core.publisher.Flux;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatClient chatClient;

    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;

    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Mock
    private ChatClient.StreamResponseSpec streamResponseSpec;

    @InjectMocks
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        // Setup the fluent API mocking
        lenient().when(chatClient.prompt()).thenReturn(requestSpec);
        lenient().when(requestSpec.user(anyString())).thenReturn(requestSpec);
        lenient().when(requestSpec.system(anyString())).thenReturn(requestSpec);
    }

    @Test
    void chat_ShouldReturnResponse_WhenSuccessful() {
        // Arrange
        String sessionId = "session-1";
        String userMessage = "Hello";
        String expectedResponse = "Hi there!";

        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        // Act
        String actualResponse = chatService.chat(sessionId, userMessage);

        // Assert
        assertEquals(expectedResponse, actualResponse);
        verify(chatClient).prompt();
        verify(requestSpec).user(userMessage);
        verify(requestSpec).call();
        verify(callResponseSpec).content();
    }

    @Test
    void chat_ShouldThrowRuntimeException_WhenErrorOccurs() {
        // Arrange
        String sessionId = "session-1";
        String userMessage = "Hello";

        when(requestSpec.call()).thenThrow(new RuntimeException("API Error"));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> 
            chatService.chat(sessionId, userMessage)
        );
        assertTrue(exception.getMessage().contains("Erreur lors du chat"));
    }

    @Test
    void chatStream_ShouldReturnFlux_WhenSuccessful() {
        // Arrange
        String sessionId = "session-1";
        String userMessage = "Hello";
        Flux<String> expectedFlux = Flux.just("Hi", " there", "!");

        when(requestSpec.stream()).thenReturn(streamResponseSpec);
        when(streamResponseSpec.content()).thenReturn(expectedFlux);

        // Act
        Flux<String> actualFlux = chatService.chatStream(sessionId, userMessage);

        // Assert
        assertNotNull(actualFlux);
        
        verify(chatClient).prompt();
        verify(requestSpec).user(userMessage);
        verify(requestSpec).stream();
        verify(streamResponseSpec).content();
    }

    @Test
    void chatWithDomain_ShouldReturnResponse_WhenSuccessful() {
        // Arrange
        String sessionId = "session-1";
        String userMessage = "List my subscriptions";
        String domain = "abonnement";
        String expectedResponse = "Here are your subscriptions...";

        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn(expectedResponse);

        // Act
        String actualResponse = chatService.chatWithDomain(sessionId, userMessage, domain);

        // Assert
        assertEquals(expectedResponse, actualResponse);
        verify(requestSpec).system(contains("ABONNEMENT"));
        verify(requestSpec).user(userMessage);
    }

    @Test
    void createSession_ShouldReturnUUID() {
        // Act
        String sessionId = chatService.createSession();

        // Assert
        assertNotNull(sessionId);
        assertDoesNotThrow(() -> java.util.UUID.fromString(sessionId));
    }
}

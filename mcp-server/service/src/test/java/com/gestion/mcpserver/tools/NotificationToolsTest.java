package com.gestion.mcpserver.tools;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationToolsTest {

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private NotificationTools notificationTools;

    private static final String BASE_URL = "http://localhost:8083";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(notificationTools, "baseUrl", BASE_URL);
    }

    @Test
    void testEnvoyerNotification_Success() {
        String expectedResponse = "{\"status\":\"ENVOYEE\"}";
        setupMockWebClientPost(expectedResponse);

        String result = notificationTools.envoyerNotification("client-123", "EMAIL", "BIENVENUE", "Welcome!");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testEnvoyerNotification_Error() {
        when(webClientBuilder.build()).thenThrow(new RuntimeException("Notification service error"));

        String result = notificationTools.envoyerNotification("client-123", "EMAIL", "BIENVENUE", "Welcome!");

        assertTrue(result.contains("error"));
        assertTrue(result.contains("envoyer_notification failed"));
    }

    @Test
    void testListNotifications_Success() {
        String expectedResponse = "[{\"id\":\"notif-1\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = notificationTools.listNotifications("client-123", "EMAIL", "ENVOYEE", 1, 10);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testEnvoyerNotificationMasse_Success() {
        String expectedResponse = "{\"jobId\":\"job-123\"}";
        setupMockWebClientPost(expectedResponse);

        String result = notificationTools.envoyerNotificationMasse("ACTIF", "SMS", "Broadcast message");

        assertEquals(expectedResponse, result);
    }

    private void setupMockWebClientGet(String response) {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(response));
    }

    private void setupMockWebClientPost(String response) {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(response));
    }
}

package com.gestion.mcpserver.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbonnementToolsTest {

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

    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private AbonnementTools abonnementTools;

    private static final String BASE_URL = "http://localhost:8081";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(abonnementTools, "baseUrl", BASE_URL);
        ReflectionTestUtils.setField(abonnementTools, "objectMapper", objectMapper);
    }

    @Test
    void testGetAbonnement_Success() {
        String id = "123";
        String expectedResponse = "{\"id\":\"123\", \"status\":\"ACTIF\"}";

        setupMockWebClientGet(expectedResponse);

        String result = abonnementTools.getAbonnement(id);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetAbonnement_Error() {
        String id = "123";
        when(webClientBuilder.build()).thenThrow(new RuntimeException("Connection refused"));

        String result = abonnementTools.getAbonnement(id);

        assertTrue(result.contains("error"));
        assertTrue(result.contains("get_abonnement failed"));
    }

    @Test
    void testListAbonnements_Success() {
        String expectedResponse = "[{\"id\":\"123\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = abonnementTools.listAbonnements("ACTIF", "client123", 1, 10);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testCreateAbonnement_Success() {
        String expectedResponse = "{\"id\":\"new-id\"}";
        setupMockWebClientPost(expectedResponse);

        String result = abonnementTools.createAbonnement("client123", "plan456", "MENSUEL", "2023-01-01");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testUpdateStatutAbonnement_Success() {
        String expectedResponse = "{\"id\":\"123\", \"status\":\"SUSPENDU\"}";
        setupMockWebClientPatch(expectedResponse);

        String result = abonnementTools.updateStatutAbonnement("123", "SUSPENDU");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetAbonnementsClient_Success() {
        String expectedResponse = "[{\"id\":\"123\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = abonnementTools.getAbonnementsClient("client123");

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

    private void setupMockWebClientPatch(String response) {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.patch()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(response));
    }
}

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
class PaiementToolsTest {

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
    private PaiementTools paiementTools;

    private static final String BASE_URL = "http://localhost:8086";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(paiementTools, "baseUrl", BASE_URL);
    }

    @Test
    void testGetPaiement_Success() {
        String expectedResponse = "{\"id\":\"paiement-1\"}";
        setupMockWebClientGet(expectedResponse);

        String result = paiementTools.getPaiement("paiement-1");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testListPaiements_Success() {
        String expectedResponse = "[{\"id\":\"paiement-1\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = paiementTools.listPaiements("abo-1", "VALIDE", "2023-01-01", "2023-01-31", 1, 10);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testCreatePaiement_Success() {
        String expectedResponse = "{\"id\":\"new-paiement-id\"}";
        setupMockWebClientPost(expectedResponse);

        String result = paiementTools.createPaiement("abo-1", 100.0, "CARTE", "EUR", "2023-01-15T10:00:00Z");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testStatistiquesPaiements_Success() {
        String expectedResponse = "{\"revenuTotal\":5000.0}";
        setupMockWebClientGet(expectedResponse);

        String result = paiementTools.statistiquesPaiements("2023-01");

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

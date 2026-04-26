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
class FacturationToolsTest {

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
    private FacturationTools facturationTools;

    private static final String BASE_URL = "http://localhost:8085";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(facturationTools, "baseUrl", BASE_URL);
    }

    @Test
    void testGetFacture_Success() {
        String expectedResponse = "{\"id\":\"facture-1\"}";
        setupMockWebClientGet(expectedResponse);

        String result = facturationTools.getFacture("facture-1");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testListFactures_Success() {
        String expectedResponse = "[{\"id\":\"facture-1\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = facturationTools.listFactures("abo-1", "PAYEE", "2023-01", 1, 10);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGenererFacture_Success() {
        String expectedResponse = "{\"id\":\"new-facture-id\"}";
        setupMockWebClientPost(expectedResponse);

        String result = facturationTools.genererFacture("abo-1", "2023-01", 5.0);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testRapportFacturation_Success() {
        String expectedResponse = "{\"total\":1000.0}";
        setupMockWebClientGet(expectedResponse);

        String result = facturationTools.rapportFacturation("2023-01");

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

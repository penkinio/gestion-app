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
class ClientToolsTest {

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
    private ClientTools clientTools;

    private static final String BASE_URL = "http://localhost:8082";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(clientTools, "baseUrl", BASE_URL);
    }

    @Test
    void testGetClient_Success() {
        String id = "client-123";
        String expectedResponse = "{\"id\":\"client-123\", \"nom\":\"John Doe\"}";
        setupMockWebClientGet(expectedResponse);

        String result = clientTools.getClient(id);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testGetClient_Error() {
        String id = "client-123";
        when(webClientBuilder.build()).thenThrow(new RuntimeException("API Down"));

        String result = clientTools.getClient(id);

        assertTrue(result.contains("error"));
        assertTrue(result.contains("get_client failed"));
    }

    @Test
    void testListClients_Success() {
        String expectedResponse = "[{\"id\":\"client-123\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = clientTools.listClients("John", true, 1, 10);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testCreateClient_Success() {
        String expectedResponse = "{\"id\":\"new-client-id\"}";
        setupMockWebClientPost(expectedResponse);

        String result = clientTools.createClient("Jane Doe", "jane@example.com", "123456789", "Main St");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testUpdateClient_Success() {
        String expectedResponse = "{\"id\":\"client-123\", \"nom\":\"John Updated\"}";
        setupMockWebClientPut(expectedResponse);

        String result = clientTools.updateClient("client-123", "John Updated", null, null);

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

    private void setupMockWebClientPut(String response) {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.put()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(response));
    }
}

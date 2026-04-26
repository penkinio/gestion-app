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
class PlanToolsTest {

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
    private PlanTools planTools;

    private static final String BASE_URL = "http://localhost:8084";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(planTools, "baseUrl", BASE_URL);
    }

    @Test
    void testGetPlan_Success() {
        String expectedResponse = "{\"id\":\"plan-1\", \"nom\":\"Basic\"}";
        setupMockWebClientGet(expectedResponse);

        String result = planTools.getPlan("plan-1");

        assertEquals(expectedResponse, result);
    }

    @Test
    void testListPlans_Success() {
        String expectedResponse = "[{\"id\":\"plan-1\"}]";
        setupMockWebClientGet(expectedResponse);

        String result = planTools.listPlans(true);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testCreatePlan_Success() {
        String expectedResponse = "{\"id\":\"new-plan-id\"}";
        setupMockWebClientPost(expectedResponse);

        String result = planTools.createPlan("Premium", "Best plan", 29.99, 299.99, 50);

        assertEquals(expectedResponse, result);
    }

    @Test
    void testComparerPlans_Success() {
        String p1Response = "{\"id\":\"p1\"}";
        String p2Response = "{\"id\":\"p2\"}";

        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just(p1Response), Mono.just(p2Response));

        String result = planTools.comparerPlans("p1", "p2");

        assertTrue(result.contains("\"plan1\":" + p1Response));
        assertTrue(result.contains("\"plan2\":" + p2Response));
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

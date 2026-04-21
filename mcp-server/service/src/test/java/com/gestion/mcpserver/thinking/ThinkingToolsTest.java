package com.gestion.mcpserver.thinking;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ThinkingToolsTest {

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private ThinkingTools thinkingTools;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(thinkingTools, "ollamaBaseUrl", "http://localhost:11434");
        ReflectionTestUtils.setField(thinkingTools, "thinkingModel", "deepseek-r1:14b");
    }

    @Test
    void testAnalyseStrategique_Success() {
        Map<String, Object> mockResponse = Map.of(
                "message", Map.of(
                        "content", "Analysis result",
                        "thinking", "Thinking process"
                )
        );

        setupMockWebClientPost(mockResponse);

        String result = thinkingTools.analyseStrategique("How to improve retention?", "abonnement", null);

        assertTrue(result.contains("Analysis result"));
        assertTrue(result.contains("Thinking process"));
    }

    @Test
    void testDiagnosticAnomalie_Success() {
        Map<String, Object> mockResponse = Map.of(
                "message", Map.of(
                        "content", "Diagnostic result",
                        "thinking", "Diagnostic thinking"
                )
        );

        setupMockWebClientPost(mockResponse);

        String result = thinkingTools.diagnosticAnomalie("Payment failed", "paiement", "Error code 500");

        assertTrue(result.contains("Diagnostic result"));
        assertTrue(result.contains("Diagnostic thinking"));
    }

    @Test
    void testRecommandationMetier_Success() {
        Map<String, Object> mockResponse = Map.of(
                "message", Map.of(
                        "content", "Recommendation result",
                        "thinking", "Recommendation thinking"
                )
        );

        setupMockWebClientPost(mockResponse);

        String result = thinkingTools.recommandationMetier("Increase MRR", "No price hike", "plan");

        assertTrue(result.contains("Recommendation result"));
        assertTrue(result.contains("Recommendation thinking"));
    }

    private void setupMockWebClientPost(Map<String, Object> response) {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.bodyValue(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(response));
    }
}

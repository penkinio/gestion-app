package com.gestion.mcpserver.prompts;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GestionPromptsTest {

    private final GestionPrompts prompts = new GestionPrompts();

    @Test
    void testAnalyserAbonnement() {
        List<Object> result = prompts.analyserAbonnement("abo-123", "Important client");
        
        assertNotNull(result);
        assertEquals(1, result.size());
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        assertEquals("user", message.get("role"));
        String content = (String) message.get("content");
        assertTrue(content.contains("abo-123"));
        assertTrue(content.contains("Important client"));
    }

    @Test
    void testDetecterRisques() {
        List<Object> result = prompts.detecterRisques("80");
        
        assertNotNull(result);
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        assertTrue(((String) message.get("content")).contains("80/100"));
    }

    @Test
    void testAnalyserClient360() {
        List<Object> result = prompts.analyserClient360("client-456");
        
        assertNotNull(result);
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        assertTrue(((String) message.get("content")).contains("client-456"));
    }

    @Test
    void testRecommanderPlan() {
        List<Object> result = prompts.recommanderPlan("client-789");
        
        assertNotNull(result);
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        assertTrue(((String) message.get("content")).contains("client-789"));
    }

    @Test
    void testAnalyserSanteFinanciere() {
        List<Object> result = prompts.analyserSanteFinanciere("2024-03");
        
        assertNotNull(result);
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        assertTrue(((String) message.get("content")).contains("2024-03"));
    }

    @Test
    void testRapportFacturationMensuel() {
        List<Object> result = prompts.rapportFacturationMensuel("2024-03");
        
        assertNotNull(result);
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        assertTrue(((String) message.get("content")).contains("2024-03"));
    }

    @Test
    void testStrategieEngagement() {
        List<Object> result = prompts.strategieEngagement("ACTIF", "RETENTION");
        
        assertNotNull(result);
        Map<String, Object> message = (Map<String, Object>) result.get(0);
        String content = (String) message.get("content");
        assertTrue(content.contains("ACTIF"));
        assertTrue(content.contains("RETENTION"));
    }
}

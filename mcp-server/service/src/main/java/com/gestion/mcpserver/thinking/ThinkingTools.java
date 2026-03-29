package com.gestion.mcpserver.thinking;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThinkingTools {

    private final WebClient.Builder webClientBuilder;

    @Value("${ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;

    @Value("${ollama.thinking-model:deepseek-r1:14b}")
    private String thinkingModel;

    private static final Pattern THINK_PATTERN =
            Pattern.compile("<think>(.*?)</think>", Pattern.DOTALL);

    // ----------------------------------------------------------------

    @Tool(name = "analyse_strategique",
            description = "Analyse stratégique approfondie avec raisonnement étendu (thinking) " +
                    "via Ollama. Idéal pour questions complexes multi-domaines.")
    public String analyseStrategique(
            @ToolParam(description = "Question ou problème à analyser en profondeur") String question,
            @ToolParam(description = "Domaine métier : abonnement, client, plan, paiement, facturation, notification") String domaine,
            @ToolParam(description = "Contexte ou données supplémentaires (optionnel)") String contexte
    ) {
        log.info("🧠 analyse_strategique domaine={}", domaine);
        return callOllamaThinking(question, domaine, contexte, true);
    }

    // ----------------------------------------------------------------

    @Tool(name = "diagnostic_anomalie",
            description = "Diagnostique une anomalie ou incident métier avec analyse causale profonde")
    public String diagnosticAnomalie(
            @ToolParam(description = "Description de l'anomalie ou de l'incident") String anomalie,
            @ToolParam(description = "Domaine concerné") String domaine,
            @ToolParam(description = "Données d'observation disponibles (optionnel)") String donnees
    ) {
        log.info("🧠 diagnostic_anomalie domaine={}", domaine);
        String question = "Diagnostique cette anomalie : " + anomalie;
        return callOllamaThinking(question, domaine, donnees, true);
    }

    // ----------------------------------------------------------------

    @Tool(name = "recommandation_metier",
            description = "Génère une recommandation métier détaillée basée sur une analyse approfondie")
    public String recommandationMetier(
            @ToolParam(description = "Contexte métier et objectif à atteindre") String contexte,
            @ToolParam(description = "Contraintes ou limites à respecter") String contraintes,
            @ToolParam(description = "Domaine métier concerné") String domaine
    ) {
        log.info("🧠 recommandation_metier domaine={}", domaine);
        String question = "Génère une recommandation pour : " + contexte +
                (contraintes != null ? ". Contraintes : " + contraintes : "");
        return callOllamaThinking(question, domaine, null, true);
    }

    // ----------------------------------------------------------------

    private String callOllamaThinking(
            String question, String domaine, String contexte, boolean enableThinking
    ) {
        try {
            String systemPrompt = buildSystemPrompt(domaine);
            String userMessage = contexte != null && !contexte.isBlank()
                    ? "Contexte :\n" + contexte + "\n\nQuestion : " + question
                    : "Question : " + question;

            Map<String, Object> request = Map.of(
                    "model", thinkingModel,
                    "stream", false,
                    "think", enableThinking,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userMessage)
                    ),
                    "options", Map.of("temperature", 1, "num_predict", 4096)
            );

            long start = System.currentTimeMillis();

            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClientBuilder.build()
                    .post()
                    .uri(ollamaBaseUrl + "/api/chat")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            long duration = System.currentTimeMillis() - start;

            if (response == null) return "{\"error\":\"Pas de réponse Ollama\"}";

            @SuppressWarnings("unchecked")
            Map<String, Object> message = (Map<String, Object>) response.get("message");
            String rawContent = message != null ? (String) message.get("content") : "";
            String thinking = message != null ? (String) message.get("thinking") : null;

            // Fallback : extraire <think>...</think>
            if (thinking == null || thinking.isBlank()) {
                thinking = extractThinking(rawContent);
                rawContent = removeThinkingTags(rawContent);
            }

            log.info("✅ Thinking terminé en {}ms", duration);

            return String.format("""
                            {
                              "thinking": %s,
                              "response": "%s",
                              "model":    "%s",
                              "duration_ms": %d
                            }
                            """,
                    thinking != null
                            ? "\"" + thinking.replace("\"", "\\\"").replace("\n", "\\n") + "\""
                            : "null",
                    rawContent.trim().replace("\"", "\\\"").replace("\n", "\\n"),
                    thinkingModel,
                    duration
            );

        } catch (Exception e) {
            log.error("Erreur Ollama thinking: {}", e.getMessage());
            return "{\"error\":\"Ollama thinking failed: " + e.getMessage() + "\"}";
        }
    }

    private String buildSystemPrompt(String domaine) {
        String expertise = switch (domaine != null ? domaine.toLowerCase() : "") {
            case "abonnement" -> "gestion des abonnements SaaS (lifecycle, rétention)";
            case "client" -> "gestion relation client CRM (LTV, segmentation)";
            case "plan" -> "stratégie tarifaire (pricing, upsell/cross-sell)";
            case "paiement" -> "traitement paiements et recouvrement (PSP, rejets)";
            case "facturation" -> "facturation et comptabilité (TVA, avoirs, conformité)";
            case "notification" -> "communication client et marketing automation";
            default -> "gestion d'application SaaS multi-domaines";
        };
        return """
                Tu es un expert senior en %s.
                Analyse les problèmes avec rigueur, identifie les causes racines,
                évalue les risques et propose des actions concrètes et priorisées.
                Raisonne étape par étape. Réponds en français.
                """.formatted(expertise);
    }

    private String extractThinking(String content) {
        if (content == null) return null;
        Matcher m = THINK_PATTERN.matcher(content);
        return m.find() ? m.group(1).trim() : null;
    }

    private String removeThinkingTags(String content) {
        if (content == null) return "";
        return content.replaceAll("<think>.*?</think>", "").trim();
    }
}
package com.gestion.mcpserverservice.mcp.thinking;

import com.gestion.mcpserverservice.mcp.dto.OllamaRequest;
import com.gestion.mcpserverservice.mcp.dto.OllamaRequest.Message;
import com.gestion.mcpserverservice.mcp.dto.OllamaRequest.Options;
import com.gestion.mcpserverservice.mcp.dto.OllamaResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class ThinkingService {

    private final WebClient ollamaClient;

    @Value("${ollama.thinking-model:deepseek-r1:8b}")
    private String thinkingModel;

    // Regex pour extraire les balises <think>...</think>
    private static final Pattern THINK_PATTERN =
            Pattern.compile("<think>(.*?)</think>", Pattern.DOTALL);

    public ThinkingService(@Qualifier("ollamaWebClient") WebClient ollamaClient) {
        this.ollamaClient = ollamaClient;
    }

    /**
     * Analyse approfondie avec raisonnement étendu via Ollama (deepseek-r1 / qwen3)
     */
    public ThinkingResult analyze(String question, String context, String domain) {
        log.info("🧠 Thinking analysis — domaine: {} | modèle: {}", domain, thinkingModel);

        String systemPrompt = buildSystemPrompt(domain);
        String userMessage  = buildUserMessage(question, context);

        List<Message> messages = new ArrayList<>();
        messages.add(Message.builder().role("system").content(systemPrompt).build());
        messages.add(Message.builder().role("user").content(userMessage).build());

        OllamaRequest request = OllamaRequest.builder()
                .model(thinkingModel)
                .stream(false)
                .think(true)                    // active le thinking natif (qwen3 / deepseek-r1)
                .messages(messages)
                .options(Options.builder()
                        .temperature(1)
                        .numPredict(4096)
                        .build())
                .build();

        try {
            long start = System.currentTimeMillis();

            OllamaResponse response = ollamaClient.post()
                    .uri("/api/chat")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .block();

            long duration = System.currentTimeMillis() - start;

            if (response == null || response.getMessage() == null) {
                return ThinkingResult.builder()
                        .thinking(null)
                        .response("Aucune réponse reçue d'Ollama")
                        .model(thinkingModel)
                        .durationMs(duration)
                        .build();
            }

            String rawContent = response.getMessage().getContent();
            String thinking   = response.getMessage().getThinking(); // natif si dispo

            // Fallback : extraire <think>...</think> du contenu texte
            if (thinking == null || thinking.isBlank()) {
                thinking = extractThinking(rawContent);
                rawContent = removeThinkingTags(rawContent);
            }

            log.info("✅ Thinking terminé en {}ms", duration);

            return ThinkingResult.builder()
                    .thinking(thinking)
                    .response(rawContent.trim())
                    .model(thinkingModel)
                    .durationMs(duration)
                    .build();

        } catch (Exception e) {
            log.error("Erreur Ollama thinking: {}", e.getMessage());
            return ThinkingResult.builder()
                    .thinking(null)
                    .response("Erreur Ollama : " + e.getMessage())
                    .model(thinkingModel)
                    .durationMs(0L)
                    .build();
        }
    }

    /**
     * Appel simple sans thinking (pour les tools/prompts)
     */
    public String complete(String systemPrompt, String userMessage) {
        OllamaRequest request = OllamaRequest.builder()
                .model(thinkingModel)
                .stream(false)
                .think(false)
                .messages(List.of(
                        Message.builder().role("system").content(systemPrompt).build(),
                        Message.builder().role("user").content(userMessage).build()
                ))
                .options(Options.builder().temperature(1).numPredict(2048).build())
                .build();

        try {
            OllamaResponse response = ollamaClient.post()
                    .uri("/api/chat")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(OllamaResponse.class)
                    .block();

            return response != null && response.getMessage() != null
                    ? response.getMessage().getContent()
                    : "Pas de réponse";
        } catch (Exception e) {
            log.error("Erreur Ollama complete: {}", e.getMessage());
            return "Erreur : " + e.getMessage();
        }
    }

    // ---- Helpers ----

    private String buildSystemPrompt(String domain) {
        String expertise = switch (domain != null ? domain.toLowerCase() : "") {
            case "abonnement"   -> "gestion des abonnements SaaS (lifecycle, rétention, renouvellement)";
            case "client"       -> "gestion de la relation client (CRM, LTV, segmentation)";
            case "plan"         -> "stratégie tarifaire et gestion des offres (pricing, upsell)";
            case "paiement"     -> "traitement des paiements et recouvrement (PSP, rejets, fraude)";
            case "facturation"  -> "facturation et comptabilité (TVA, avoirs, conformité)";
            case "notification" -> "stratégie de communication et engagement client (CRM, automation)";
            default             -> "gestion d'application SaaS multi-domaines";
        };

        return """
            Tu es un expert en %s.
            Analyse les problèmes en profondeur, identifie les risques et opportunités.
            Raisonne étape par étape avant de formuler ta réponse.
            Sois précis, structuré et orienté action.
            Réponds en français.
            """.formatted(expertise);
    }

    private String buildUserMessage(String question, String context) {
        if (context != null && !context.isBlank()) {
            return "Contexte :\n" + context + "\n\nQuestion : " + question;
        }
        return "Question : " + question;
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
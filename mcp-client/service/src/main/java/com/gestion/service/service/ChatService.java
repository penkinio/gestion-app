package com.gestion.service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatClient chatClient;

    // Historique des conversations en mémoire (par sessionId)
    private final Map<String, List<org.springframework.ai.chat.messages.Message>> sessions =
            new ConcurrentHashMap<>();

    // ----------------------------------------------------------------

    /**
     * Chat simple — réponse complète
     */
    public String chat(String sessionId, String userMessage) {
        log.info("💬 Chat session={} message={}", sessionId, userMessage);

        try {
            String response = chatClient.prompt()
                    .user(userMessage)
                    .call()
                    .content();

            log.info("✅ Réponse reçue pour session={}", sessionId);
            return response;

        } catch (Exception e) {
            log.error("Erreur chat session={}: {}", sessionId, e.getMessage());
            throw new RuntimeException("Erreur lors du chat : " + e.getMessage(), e);
        }
    }

    // ----------------------------------------------------------------

    /**
     * Chat streaming — retourne un Flux pour SSE
     */
    public Flux<String> chatStream(String sessionId, String userMessage) {
        log.info("🌊 Chat stream session={}", sessionId);

        return chatClient.prompt()
                .user(userMessage)
                .stream()
                .content()
                .doOnError(e -> log.error("Erreur stream session={}: {}", sessionId, e.getMessage()));
    }

    // ----------------------------------------------------------------

    /**
     * Chat avec domaine forcé — injecte un contexte métier spécifique
     */
    public String chatWithDomain(String sessionId, String userMessage, String domain) {
        log.info("💬 Chat domain={} session={}", domain, sessionId);

        String domainContext = buildDomainContext(domain);

        try {
            return chatClient.prompt()
                    .system(domainContext)
                    .user(userMessage)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("Erreur chat domain={}: {}", domain, e.getMessage());
            throw new RuntimeException("Erreur : " + e.getMessage(), e);
        }
    }

    // ----------------------------------------------------------------

    /**
     * Génère un nouveau sessionId
     */
    public String createSession() {
        return UUID.randomUUID().toString();
    }

    // ----------------------------------------------------------------

    private String buildDomainContext(String domain) {
        return switch (domain.toLowerCase()) {
            case "abonnement" -> """
                    Focus sur le domaine ABONNEMENT.
                    Utilise en priorité les tools : get_abonnement, list_abonnements,
                    create_abonnement, update_statut_abonnement, get_abonnements_client.
                    """;
            case "client" -> """
                    Focus sur le domaine CLIENT.
                    Utilise en priorité les tools : get_client, list_clients,
                    create_client, update_client.
                    """;
            case "plan" -> """
                    Focus sur le domaine PLAN.
                    Utilise en priorité les tools : get_plan, list_plans,
                    create_plan, comparer_plans.
                    """;
            case "paiement" -> """
                    Focus sur le domaine PAIEMENT.
                    Utilise en priorité les tools : get_paiement, list_paiements,
                    create_paiement, statistiques_paiements.
                    """;
            case "facturation" -> """
                    Focus sur le domaine FACTURATION.
                    Utilise en priorité les tools : get_facture, list_factures,
                    generer_facture, rapport_facturation.
                    """;
            case "notification" -> """
                    Focus sur le domaine NOTIFICATION.
                    Utilise en priorité les tools : envoyer_notification,
                    list_notifications, envoyer_notification_masse.
                    """;
            default -> "Utilise tous les domaines disponibles selon la question.";
        };
    }
}
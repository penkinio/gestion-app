package com.gestion.mcpserver.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationTools {

    private final WebClient.Builder webClientBuilder;

    @Value("${mcp.services.notification-url}")
    private String baseUrl;

    @Tool(name = "envoyer_notification",
            description = "Envoie une notification à un client via EMAIL, SMS ou PUSH")
    public String envoyerNotification(
            @ToolParam(description = "UUID du client destinataire") String clientId,
            @ToolParam(description = "Canal : EMAIL, SMS ou PUSH") String canal,
            @ToolParam(description = "Type : BIENVENUE, RAPPEL_PAIEMENT, EXPIRATION ou PROMO") String type,
            @ToolParam(description = "Contenu personnalisé du message (optionnel)") String message
    ) {
        log.info("🟠 envoyer_notification clientId={} canal={} type={}", clientId, canal, type);
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("clientId", clientId);
            body.put("canal", canal);
            body.put("type", type);
            if (message != null) body.put("message", message);
            return webClientBuilder.build()
                    .post().uri(baseUrl + "/api/notifications/envoyer")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("envoyer_notification", e);
        }
    }

    @Tool(name = "list_notifications",
            description = "Liste les notifications envoyées avec filtres")
    public String listNotifications(
            @ToolParam(description = "UUID du client (optionnel)") String clientId,
            @ToolParam(description = "Canal : EMAIL, SMS, PUSH (optionnel)") String canal,
            @ToolParam(description = "Statut : ENVOYEE, ECHOUEE, EN_ATTENTE (optionnel)") String statut,
            @ToolParam(description = "Numéro de page (défaut: 1)") Integer page,
            @ToolParam(description = "Taille de la page (défaut: 10)") Integer pageSize
    ) {
        log.info("🟠 list_notifications clientId={}", clientId);
        try {
            StringBuilder url = new StringBuilder(baseUrl + "/api/notifications?");
            if (clientId != null) url.append("clientId=").append(clientId).append("&");
            if (canal != null) url.append("canal=").append(canal).append("&");
            if (statut != null) url.append("statut=").append(statut).append("&");
            url.append("page=").append(page != null ? page : 1).append("&");
            url.append("pageSize=").append(pageSize != null ? pageSize : 10);
            return webClientBuilder.build()
                    .get().uri(url.toString())
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("list_notifications", e);
        }
    }

    @Tool(name = "envoyer_notification_masse",
            description = "Envoie une notification en masse à un segment de clients")
    public String envoyerNotificationMasse(
            @ToolParam(description = "Segment cible : ACTIF, EXPIRE, PROMO") String segment,
            @ToolParam(description = "Canal d'envoi : EMAIL, SMS ou PUSH") String canal,
            @ToolParam(description = "Message de la notification") String message
    ) {
        log.info("🟠 envoyer_notification_masse segment={} canal={}", segment, canal);
        try {
            Map<String, Object> body = Map.of(
                    "segment", segment,
                    "canal", canal,
                    "message", message
            );
            return webClientBuilder.build()
                    .post().uri(baseUrl + "/api/notifications/masse")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("envoyer_notification_masse", e);
        }
    }

    private String error(String tool, Exception e) {
        return "{\"error\":\"" + tool + " failed: " + e.getMessage() + "\"}";
    }
}
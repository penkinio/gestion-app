package com.gestion.mcpserver.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AbonnementTools {

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${mcp.services.abonnement-url}")
    private String baseUrl;

    // ----------------------------------------------------------------

    @Tool(name = "get_abonnement",
            description = "Récupère un abonnement par son UUID depuis le domaine Abonnement")
    public String getAbonnement(
            @ToolParam(description = "UUID de l'abonnement") String id
    ) {
        log.info("🔵 get_abonnement id={}", id);
        try {
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/abonnements/" + id)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return errorJson("get_abonnement", e);
        }
    }

    // ----------------------------------------------------------------

    @Tool(name = "list_abonnements",
            description = "Liste les abonnements avec filtres optionnels (statut, clientId, page, pageSize)")
    public String listAbonnements(
            @ToolParam(description = "Statut : ACTIF, SUSPENDU ou RESILIÉ (optionnel)") String statut,
            @ToolParam(description = "UUID du client pour filtrer (optionnel)") String clientId,
            @ToolParam(description = "Numéro de page (défaut: 1)") Integer page,
            @ToolParam(description = "Taille de la page (défaut: 10)") Integer pageSize
    ) {
        log.info("🔵 list_abonnements statut={} clientId={}", statut, clientId);
        try {
            StringBuilder url = new StringBuilder(baseUrl + "/api/abonnements?");
            if (statut != null) url.append("statut=").append(statut).append("&");
            if (clientId != null) url.append("clientId=").append(clientId).append("&");
            url.append("page=").append(page != null ? page : 1).append("&");
            url.append("pageSize=").append(pageSize != null ? pageSize : 10);
            return webClientBuilder.build()
                    .get().uri(url.toString())
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return errorJson("list_abonnements", e);
        }
    }

    // ----------------------------------------------------------------

    @Tool(name = "create_abonnement",
            description = "Crée un nouvel abonnement dans le domaine Abonnement")
    public String createAbonnement(
            @ToolParam(description = "UUID du client") String clientId,
            @ToolParam(description = "UUID du plan tarifaire") String planId,
            @ToolParam(description = "Fréquence de facturation : MENSUEL ou ANNUEL") String frequence,
            @ToolParam(description = "Date de début au format ISO 8601") String dateDebut
    ) {
        log.info("🔵 create_abonnement clientId={} planId={} frequence={}", clientId, planId, frequence);
        try {
            Map<String, Object> body = Map.of(
                    "clientId", clientId,
                    "planId", planId,
                    "frequence", frequence,
                    "dateDebut", dateDebut
            );
            return webClientBuilder.build()
                    .post().uri(baseUrl + "/api/abonnements")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return errorJson("create_abonnement", e);
        }
    }

    // ----------------------------------------------------------------

    @Tool(name = "update_statut_abonnement",
            description = "Met à jour le statut d'un abonnement (ACTIF, SUSPENDU, RESILIÉ)")
    public String updateStatutAbonnement(
            @ToolParam(description = "UUID de l'abonnement") String id,
            @ToolParam(description = "Nouveau statut de l'abonnement") String statut
    ) {
        log.info("🔵 update_statut_abonnement id={} statut={}", id, statut);
        try {
            return webClientBuilder.build()
                    .patch().uri(baseUrl + "/api/abonnements/" + id + "/statut")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(Map.of("statut", statut))
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return errorJson("update_statut_abonnement", e);
        }
    }

    // ----------------------------------------------------------------

    @Tool(name = "get_abonnements_client",
            description = "Récupère tous les abonnements d'un client")
    public String getAbonnementsClient(
            @ToolParam(description = "UUID du client") String clientId
    ) {
        log.info("🔵 get_abonnements_client clientId={}", clientId);
        try {
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/abonnements?clientId=" + clientId)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return errorJson("get_abonnements_client", e);
        }
    }

    private String errorJson(String tool, Exception e) {
        return "{\"error\":\"" + tool + " failed: " + e.getMessage() + "\"}";
    }
}
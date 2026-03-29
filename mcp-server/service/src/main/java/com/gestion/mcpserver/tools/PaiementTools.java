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
public class PaiementTools {

    private final WebClient.Builder webClientBuilder;

    @Value("${mcp.services.paiement-url}")
    private String baseUrl;

    @Tool(name = "get_paiement",
            description = "Récupère un paiement par son UUID")
    public String getPaiement(
            @ToolParam(description = "UUID du paiement") String id
    ) {
        log.info("🔴 get_paiement id={}", id);
        try {
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/paiements/" + id)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("get_paiement", e);
        }
    }

    @Tool(name = "list_paiements",
            description = "Liste les paiements avec filtres (abonnement, statut, période)")
    public String listPaiements(
            @ToolParam(description = "UUID de l'abonnement (optionnel)") String abonnementId,
            @ToolParam(description = "Statut : EN_ATTENTE, VALIDE, ECHEC, REMBOURSE (optionnel)") String statut,
            @ToolParam(description = "Date début de recherche au format ISO 8601 (optionnel)") String dateDebut,
            @ToolParam(description = "Date fin de recherche au format ISO 8601 (optionnel)") String dateFin,
            @ToolParam(description = "Numéro de page (défaut: 1)") Integer page,
            @ToolParam(description = "Taille de la page (défaut: 10)") Integer pageSize
    ) {
        log.info("🔴 list_paiements abonnementId={} statut={}", abonnementId, statut);
        try {
            StringBuilder url = new StringBuilder(baseUrl + "/api/paiements?");
            if (abonnementId != null) url.append("abonnementId=").append(abonnementId).append("&");
            if (statut != null) url.append("statut=").append(statut).append("&");
            if (dateDebut != null) url.append("dateDebut=").append(dateDebut).append("&");
            if (dateFin != null) url.append("dateFin=").append(dateFin).append("&");
            url.append("page=").append(page != null ? page : 1).append("&");
            url.append("pageSize=").append(pageSize != null ? pageSize : 10);
            return webClientBuilder.build()
                    .get().uri(url.toString())
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("list_paiements", e);
        }
    }

    @Tool(name = "create_paiement",
            description = "Enregistre un nouveau paiement pour un abonnement")
    public String createPaiement(
            @ToolParam(description = "UUID de l'abonnement") String abonnementId,
            @ToolParam(description = "Montant du paiement") Double montant,
            @ToolParam(description = "Méthode : CARTE, VIREMENT ou PRELEVEMENT") String methode,
            @ToolParam(description = "Devise (défaut: EUR)") String devise,
            @ToolParam(description = "Date du paiement au format ISO 8601 (optionnel)") String datePaiement
    ) {
        log.info("🔴 create_paiement abonnementId={} montant={}", abonnementId, montant);
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("abonnementId", abonnementId);
            body.put("montant", montant);
            body.put("methode", methode);
            body.put("devise", devise != null ? devise : "EUR");
            if (datePaiement != null) body.put("datePaiement", datePaiement);
            return webClientBuilder.build()
                    .post().uri(baseUrl + "/api/paiements")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("create_paiement", e);
        }
    }

    @Tool(name = "statistiques_paiements",
            description = "Récupère les statistiques de paiements pour une période")
    public String statistiquesPaiements(
            @ToolParam(description = "Période au format YYYY-MM (ex: 2024-03)") String periode
    ) {
        log.info("🔴 statistiques_paiements periode={}", periode);
        try {
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/paiements/stats?periode=" + periode)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("statistiques_paiements", e);
        }
    }

    private String error(String tool, Exception e) {
        return "{\"error\":\"" + tool + " failed: " + e.getMessage() + "\"}";
    }
}
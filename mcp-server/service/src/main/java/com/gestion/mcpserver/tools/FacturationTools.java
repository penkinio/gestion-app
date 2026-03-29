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
public class FacturationTools {

    private final WebClient.Builder webClientBuilder;

    @Value("${mcp.services.facturation-url}")
    private String baseUrl;

    @Tool(name = "get_facture", description = "Récupère une facture par son UUID")
    public String getFacture(@ToolParam(description = "UUID de la facture") String id) {
        log.info("🟣 get_facture id={}", id);
        try {
            return webClientBuilder.build().get().uri(baseUrl + "/api/factures/" + id).retrieve()
                    .bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("get_facture", e);
        }
    }

    @Tool(name = "list_factures", description = "Liste les factures avec filtres (abonnement, statut, période)")
    public String listFactures(
            @ToolParam(description = "UUID de l'abonnement (optionnel)") String abonnementId,
            @ToolParam(description = "Statut : BROUILLON, EMISE, PAYEE, ANNULEE (optionnel)") String statut,
            @ToolParam(description = "Période au format YYYY-MM (optionnel)") String periode,
            @ToolParam(description = "Numéro de page (défaut: 1)") Integer page,
            @ToolParam(description = "Taille de la page (défaut: 10)") Integer pageSize) {
        log.info("🟣 list_factures abonnementId={} statut={} periode={}", abonnementId, statut, periode);
        try {
            StringBuilder url = new StringBuilder(baseUrl + "/api/factures?");
            if (abonnementId != null) url.append("abonnementId=").append(abonnementId).append("&");
            if (statut != null) url.append("statut=").append(statut).append("&");
            if (periode != null) url.append("periode=").append(periode).append("&");
            url.append("page=").append(page != null ? page : 1).append("&");
            url.append("pageSize=").append(pageSize != null ? pageSize : 10);
            return webClientBuilder.build().get().uri(url.toString()).retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("list_factures", e);
        }
    }

    @Tool(name = "generer_facture", description = "Génère une facture pour un abonnement sur une période donnée")
    public String genererFacture(
            @ToolParam(description = "UUID de l'abonnement") String abonnementId,
            @ToolParam(description = "Période au format YYYY-MM") String periode,
            @ToolParam(description = "Pourcentage de remise (défaut: 0)") Double remisePct) {
        log.info("🟣 generer_facture abonnementId={} periode={}", abonnementId, periode);
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("abonnementId", abonnementId);
            body.put("periode", periode);
            body.put("remisePct", remisePct != null ? remisePct : 0);
            return webClientBuilder.build().post().uri(baseUrl + "/api/factures/generer")
                    .contentType(MediaType.APPLICATION_JSON).bodyValue(body).retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("generer_facture", e);
        }
    }

    @Tool(name = "rapport_facturation", description = "Génère un rapport de facturation pour une période")
    public String rapportFacturation(@ToolParam(description = "Période au format YYYY-MM") String periode) {
        log.info("🟣 rapport_facturation periode={}", periode);
        try {
            return webClientBuilder.build().get().uri(baseUrl + "/api/factures/rapport?periode=" + periode)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("rapport_facturation", e);
        }
    }

    private String error(String tool, Exception e) {
        return "{\"error\":\"" + tool + " failed: " + e.getMessage() + "\"}";
    }
}
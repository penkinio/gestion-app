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
public class PlanTools {

    private final WebClient.Builder webClientBuilder;

    @Value("${mcp.services.plan-url}")
    private String baseUrl;

    @Tool(name = "get_plan",
            description = "Récupère un plan tarifaire par son UUID")
    public String getPlan(
            @ToolParam(description = "UUID du plan") String id
    ) {
        log.info("🟡 get_plan id={}", id);
        try {
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/plans/" + id)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("get_plan", e);
        }
    }

    @Tool(name = "list_plans",
            description = "Liste tous les plans tarifaires disponibles")
    public String listPlans(
            @ToolParam(description = "Filtrer par actif uniquement (défaut: true)") Boolean actif
    ) {
        log.info("🟡 list_plans");
        try {
            boolean filter = actif == null || actif;
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/plans?actif=" + filter)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("list_plans", e);
        }
    }

    @Tool(name = "create_plan",
            description = "Crée un nouveau plan tarifaire")
    public String createPlan(
            @ToolParam(description = "Nom du plan") String nom,
            @ToolParam(description = "Description du plan") String description,
            @ToolParam(description = "Prix mensuel en euros") Double prixMensuel,
            @ToolParam(description = "Prix annuel en euros") Double prixAnnuel,
            @ToolParam(description = "Limite d'utilisateurs") Integer limiteUtilisateurs
    ) {
        log.info("🟡 create_plan nom={}", nom);
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("nom", nom);
            body.put("description", description);
            body.put("prixMensuel", prixMensuel);
            body.put("prixAnnuel", prixAnnuel);
            body.put("limiteUtilisateurs", limiteUtilisateurs);
            return webClientBuilder.build()
                    .post().uri(baseUrl + "/api/plans")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("create_plan", e);
        }
    }

    @Tool(name = "comparer_plans",
            description = "Compare deux plans tarifaires côte à côte")
    public String comparerPlans(
            @ToolParam(description = "UUID du premier plan") String planId1,
            @ToolParam(description = "UUID du deuxième plan") String planId2
    ) {
        log.info("🟡 comparer_plans {} vs {}", planId1, planId2);
        try {
            String p1 = webClientBuilder.build()
                    .get().uri(baseUrl + "/api/plans/" + planId1)
                    .retrieve().bodyToMono(String.class).block();
            String p2 = webClientBuilder.build()
                    .get().uri(baseUrl + "/api/plans/" + planId2)
                    .retrieve().bodyToMono(String.class).block();
            return "{\"plan1\":" + p1 + ",\"plan2\":" + p2 + "}";
        } catch (Exception e) {
            return error("comparer_plans", e);
        }
    }

    private String error(String tool, Exception e) {
        return "{\"error\":\"" + tool + " failed: " + e.getMessage() + "\"}";
    }
}
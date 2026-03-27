package com.gestion.mcpserverservice.mcp.tools.abonnement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.mcpserverservice.mcp.dto.McpResponse;
import com.gestion.mcpserverservice.mcp.dto.ToolDefinition;
import com.gestion.mcpserverservice.mcp.tools.BaseAbstractTool;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
public class UpdateStatutAbonnementTool extends BaseAbstractTool {
    @Value("${mcp.services.abonnement-url}")
    private String baseUrl;

    public UpdateStatutAbonnementTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {

        super(wc, om);
    }

    @Override public String getName()   {
        return "update_statut_abonnement";
    }

    @Override public String getDomain() {
        return "abonnement";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Met à jour le statut d'un abonnement", """
            {"type":"object",
             "properties":{
               "id":     {"type":"string"},
               "statut": {"type":"string","enum":["ACTIF","SUSPENDU","RESILIÉ"]}
             },
             "required":["id","statut"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doPatch(
            baseUrl + "/api/abonnements/" + args.get("id").asText() + "/statut",
            Map.of("statut", args.get("statut").asText())
        );
    }
}
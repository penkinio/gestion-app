package com.gestion.mcpserverservice.mcp.tools.facturation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.mcpserverservice.mcp.dto.McpResponse;
import com.gestion.mcpserverservice.mcp.dto.ToolDefinition;
import com.gestion.mcpserverservice.mcp.tools.BaseAbstractTool;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class GenererFactureTool extends BaseAbstractTool {
    @Value("${mcp.services.facturation-url}") private String baseUrl;

    public GenererFactureTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) { super(wc, om); }

    @Override public String getName()   { return "generer_facture"; }
    @Override public String getDomain() { return "facturation"; }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Génère une facture pour un abonnement", """
            {"type":"object",
             "properties":{
               "abonnementId": {"type":"string"},
               "periode":      {"type":"string","description":"ex: 2024-03"},
               "remisePct":    {"type":"number","default":0}
             },
             "required":["abonnementId","periode"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doPost(baseUrl + "/api/factures/generer", args);
    }
}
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

@Component
public class GetAbonnementTool extends BaseAbstractTool {
    @Value("${mcp.services.abonnement-url}")
    private String baseUrl;

    public GetAbonnementTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {

        super(wc, om);
    }

    @Override public String getName()   {
        return "get_abonnement";
    }
    @Override public String getDomain() {
        return "abonnement";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Récupère un abonnement par son UUID", """
            {"type":"object",
             "properties":{"id":{"type":"string","description":"UUID de l'abonnement"}},
             "required":["id"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doGet(baseUrl + "/api/abonnements/" + args.get("id").asText());
    }
}
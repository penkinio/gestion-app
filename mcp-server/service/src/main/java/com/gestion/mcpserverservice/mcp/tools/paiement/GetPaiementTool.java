package com.gestion.mcpserverservice.mcp.tools.paiement;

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
public class GetPaiementTool extends BaseAbstractTool {
    @Value("${mcp.services.paiement-url}") private String baseUrl;

    public GetPaiementTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {
        super(wc, om);
    }

    @Override public String getName()   {
        return "get_paiement";
    }

    @Override public String getDomain() {
        return "paiement";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Récupère un paiement par UUID", """
            {"type":"object","properties":{"id":{"type":"string"}},"required":["id"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {

        return doGet(baseUrl + "/api/paiements/" + args.get("id").asText());
    }
}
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
public class ListAbonnementsTool extends BaseAbstractTool {
    @Value("${mcp.services.abonnement-url}")
    private String baseUrl;

    public ListAbonnementsTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {

        super(wc, om);
    }

    @Override public String getName()   {
        return "list_abonnements";
    }

    @Override public String getDomain() {
        return "abonnement";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Liste les abonnements avec filtres", """
            {"type":"object",
             "properties":{
               "statut":   {"type":"string","enum":["ACTIF","SUSPENDU","RESILIÉ"]},
               "clientId": {"type":"string"},
               "page":     {"type":"number","default":1},
               "pageSize": {"type":"number","default":10}
             }}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        StringBuilder url = new StringBuilder(baseUrl + "/api/abonnements?");
        if (args.has("statut"))   url.append("statut=").append(args.get("statut").asText()).append("&");
        if (args.has("clientId")) url.append("clientId=").append(args.get("clientId").asText()).append("&");
        if (args.has("page"))     url.append("page=").append(args.get("page").asText()).append("&");
        if (args.has("pageSize")) url.append("pageSize=").append(args.get("pageSize").asText());
        return doGet(url.toString());
    }
}
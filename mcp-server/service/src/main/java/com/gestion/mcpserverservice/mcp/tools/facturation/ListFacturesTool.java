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
public class ListFacturesTool extends BaseAbstractTool {
    @Value("${mcp.services.facturation-url}") private String baseUrl;

    public ListFacturesTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) { super(wc, om); }

    @Override public String getName()   { return "list_factures"; }
    @Override public String getDomain() { return "facturation"; }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Liste les factures avec filtres", """
            {"type":"object",
             "properties":{
               "abonnementId": {"type":"string"},
               "statut":       {"type":"string","enum":["BROUILLON","EMISE","PAYEE","ANNULEE"]},
               "periode":      {"type":"string"},
               "page":         {"type":"number","default":1},
               "pageSize":     {"type":"number","default":10}
             }}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        StringBuilder url = new StringBuilder(baseUrl + "/api/factures?");
        if (args.has("abonnementId")) url.append("abonnementId=").append(args.get("abonnementId").asText()).append("&");
        if (args.has("statut"))       url.append("statut=").append(args.get("statut").asText()).append("&");
        if (args.has("periode"))      url.append("periode=").append(args.get("periode").asText()).append("&");
        if (args.has("page"))         url.append("page=").append(args.get("page").asText()).append("&");
        if (args.has("pageSize"))     url.append("pageSize=").append(args.get("pageSize").asText());
        return doGet(url.toString());
    }
}
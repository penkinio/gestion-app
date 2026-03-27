package com.gestion.mcpserverservice.mcp.tools.notification;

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
public class ListNotificationsTool extends BaseAbstractTool {
    @Value("${mcp.services.notification-url}") private String baseUrl;

    public ListNotificationsTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) { super(wc, om); }

    @Override public String getName()   { return "list_notifications"; }
    @Override public String getDomain() { return "notification"; }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Liste les notifications envoyées", """
            {"type":"object",
             "properties":{
               "clientId": {"type":"string"},
               "canal":    {"type":"string","enum":["EMAIL","SMS","PUSH"]},
               "statut":   {"type":"string","enum":["ENVOYEE","ECHOUEE","EN_ATTENTE"]},
               "page":     {"type":"number","default":1},
               "pageSize": {"type":"number","default":10}
             }}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        StringBuilder url = new StringBuilder(baseUrl + "/api/notifications?");
        if (args.has("clientId")) url.append("clientId=").append(args.get("clientId").asText()).append("&");
        if (args.has("canal"))    url.append("canal=").append(args.get("canal").asText()).append("&");
        if (args.has("statut"))   url.append("statut=").append(args.get("statut").asText()).append("&");
        if (args.has("page"))     url.append("page=").append(args.get("page").asText()).append("&");
        if (args.has("pageSize")) url.append("pageSize=").append(args.get("pageSize").asText());
        return doGet(url.toString());
    }
}
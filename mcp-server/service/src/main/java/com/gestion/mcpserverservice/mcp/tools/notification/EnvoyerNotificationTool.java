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
public class EnvoyerNotificationTool extends BaseAbstractTool {
    @Value("${mcp.services.notification-url}") private String baseUrl;

    public EnvoyerNotificationTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) { super(wc, om); }

    @Override public String getName()   { return "envoyer_notification"; }
    @Override public String getDomain() { return "notification"; }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Envoie une notification à un client", """
            {"type":"object",
             "properties":{
               "clientId": {"type":"string"},
               "canal":    {"type":"string","enum":["EMAIL","SMS","PUSH"]},
               "type":     {"type":"string","enum":["BIENVENUE","RAPPEL_PAIEMENT","EXPIRATION","PROMO"]},
               "message":  {"type":"string"}
             },
             "required":["clientId","canal","type"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doPost(baseUrl + "/api/notifications/envoyer", args);
    }
}
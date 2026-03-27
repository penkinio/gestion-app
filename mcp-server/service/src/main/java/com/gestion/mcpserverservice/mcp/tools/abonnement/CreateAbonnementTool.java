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
public class CreateAbonnementTool extends BaseAbstractTool {
    @Value("${mcp.services.abonnement-url}")
    private String baseUrl;

    public CreateAbonnementTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {

        super(wc, om);
    }

    @Override public String getName()   {
        return "create_abonnement";
    }

    @Override public String getDomain() {
        return "abonnement";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Crée un nouvel abonnement", """
            {"type":"object",
             "properties":{
               "clientId":  {"type":"string"},
               "planId":    {"type":"string"},
               "frequence": {"type":"string","enum":["MENSUEL","ANNUEL"]},
               "dateDebut": {"type":"string","description":"ISO 8601"}
             },
             "required":["clientId","planId","frequence","dateDebut"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doPost(baseUrl + "/api/abonnements", args);
    }
}

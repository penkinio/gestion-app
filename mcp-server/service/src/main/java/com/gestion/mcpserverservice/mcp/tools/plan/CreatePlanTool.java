package com.gestion.mcpserverservice.mcp.tools.plan;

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
public class CreatePlanTool extends BaseAbstractTool {
    @Value("${mcp.services.plan-url}") private String baseUrl;

    public CreatePlanTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {
        super(wc, om);
    }

    @Override public String getName()   {
        return "create_plan";
    }

    @Override public String getDomain() {
        return "plan";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Crée un nouveau plan tarifaire", """
            {"type":"object",
             "properties":{
               "nom":         {"type":"string"},
               "description": {"type":"string"},
               "prixMensuel": {"type":"number"},
               "prixAnnuel":  {"type":"number"},
               "features":    {"type":"array","items":{"type":"string"}}
             },
             "required":["nom","prixMensuel","prixAnnuel"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {

        return doPost(baseUrl + "/api/plans", args);
    }
}
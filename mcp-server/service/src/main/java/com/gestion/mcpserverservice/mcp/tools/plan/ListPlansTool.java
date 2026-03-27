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
public class ListPlansTool extends BaseAbstractTool {
    @Value("${mcp.services.plan-url}") private String baseUrl;

    public ListPlansTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {
        super(wc, om);
    }

    @Override public String getName()   {
        return "list_plans";
    }

    @Override public String getDomain() {
        return "plan";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Liste tous les plans disponibles", """
            {"type":"object","properties":{"actif":{"type":"boolean","default":true}}}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        boolean actif = !args.has("actif") || args.get("actif").asBoolean();
        return doGet(baseUrl + "/api/plans?actif=" + actif);
    }
}
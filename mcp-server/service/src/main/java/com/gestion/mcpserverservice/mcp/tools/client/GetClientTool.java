package com.gestion.mcpserverservice.mcp.tools.client;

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
public class GetClientTool extends BaseAbstractTool {
    @Value("${mcp.services.client-url}") private String baseUrl;

    public GetClientTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper om) {
        super(wc, om);
    }

    @Override public String getName()   {
        return "get_client";
    }

    @Override public String getDomain() {
        return "client";
    }

    @Override
    public ToolDefinition getDefinition() {
        return buildDefinition(getName(), "Récupère un client par son UUID", """
            {"type":"object",
             "properties":{"id":{"type":"string"}},
             "required":["id"]}
            """);
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doGet(baseUrl + "/api/clients/" + args.get("id").asText());
    }
}

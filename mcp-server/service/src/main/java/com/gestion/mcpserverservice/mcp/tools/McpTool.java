package com.gestion.mcpserverservice.mcp.tools;

import com.fasterxml.jackson.databind.JsonNode;
import com.gestion.mcpserverservice.mcp.dto.McpResponse;
import com.gestion.mcpserverservice.mcp.dto.ToolDefinition;


public interface McpTool {
    String         getName();
    String         getDomain();      // abonnement | client | plan | paiement | facturation | notification
    ToolDefinition getDefinition();
    McpResponse execute(JsonNode args);
}

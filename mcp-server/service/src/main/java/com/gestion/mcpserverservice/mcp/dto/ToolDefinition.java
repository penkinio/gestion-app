package com.gestion.mcpserverservice.mcp.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ToolDefinition {
    private String   name;
    private String   description;
    private JsonNode inputSchema;
}

package com.gestion.mcpserverservice.mcp.prompts;

import java.util.Map;

public interface McpPrompt {
    String getName();
    String getDescription();
    String getDomain();
    String render(Map<String, String> args);
}
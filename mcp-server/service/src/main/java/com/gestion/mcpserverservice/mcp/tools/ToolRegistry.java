package com.gestion.mcpserverservice.mcp.tools;

import com.gestion.mcpserverservice.mcp.dto.ToolDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ToolRegistry {

    private final List<McpTool> tools;   // injection automatique par Spring

    public List<ToolDefinition> listTools() {
        return tools.stream().map(McpTool::getDefinition).collect(Collectors.toList());
    }

    public List<ToolDefinition> listByDomain(String domain) {
        return tools.stream()
            .filter(t -> t.getDomain().equalsIgnoreCase(domain))
            .map(McpTool::getDefinition)
            .collect(Collectors.toList());
    }

    public McpTool getTool(String name) {
        return tools.stream()
            .filter(t -> t.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Tool inconnu : " + name));
    }

    public Map<String, List<String>> toolsByDomain() {
        return tools.stream().collect(
            Collectors.groupingBy(
                McpTool::getDomain,
                Collectors.mapping(McpTool::getName, Collectors.toList())
            )
        );
    }
}
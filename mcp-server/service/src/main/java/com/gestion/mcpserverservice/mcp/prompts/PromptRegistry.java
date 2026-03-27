package com.gestion.mcpserverservice.mcp.prompts;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PromptRegistry {

    private final List<McpPrompt> prompts;

    public List<Map<String, String>> listPrompts() {
        return prompts.stream()
            .map(p -> Map.of(
                "name",        p.getName(),
                "description", p.getDescription(),
                "domain",      p.getDomain()
            ))
            .collect(Collectors.toList());
    }

    public String render(String name, Map<String, String> args) {
        return prompts.stream()
            .filter(p -> p.getName().equals(name))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Prompt inconnu : " + name))
            .render(args);
    }
}
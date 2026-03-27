package com.gestion.mcpserverservice.mcp.server;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.mcpserverservice.mcp.dto.McpResponse;
import com.gestion.mcpserverservice.mcp.prompts.PromptRegistry;
import com.gestion.mcpserverservice.mcp.thinking.ThinkingResult;
import com.gestion.mcpserverservice.mcp.thinking.ThinkingService;
import com.gestion.mcpserverservice.mcp.tools.ToolRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("/mcp")
@RequiredArgsConstructor
public class McpServerHandler {

    private final ToolRegistry toolRegistry;
    private final PromptRegistry promptRegistry;
    private final ThinkingService thinkingService;
    private final ObjectMapper    objectMapper;

    // ===== TOOLS =====
    @GetMapping("/tools")
    public Map<String, Object> listTools() {
        return Map.of(
            "tools",         toolRegistry.listTools(),
            "total",         toolRegistry.listTools().size(),
            "by_domain",     toolRegistry.toolsByDomain()
        );
    }

    @GetMapping("/tools/{domain}")
    public Map<String, Object> listToolsByDomain(@PathVariable String domain) {
        return Map.of("tools", toolRegistry.listByDomain(domain), "domain", domain);
    }

    @PostMapping("/tools/call")
    public McpResponse callTool(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        log.info("▶ Tool : {}", name);

        try {
            JsonNode args = objectMapper.valueToTree(body.get("arguments"));

            // Tool thinking transversal (utilise Ollama)
            if ("thinking_analysis".equals(name)) {
                return executeThinking(args);
            }

            return toolRegistry.getTool(name).execute(args);

        } catch (Exception e) {
            log.error("Erreur tool {}: {}", name, e.getMessage());
            return McpResponse.error(e.getMessage());
        }
    }

    // ===== PROMPTS =====
    @GetMapping("/prompts")
    public Map<String, Object> listPrompts() {
        return Map.of("prompts", promptRegistry.listPrompts());
    }

    @PostMapping("/prompts/get")
    public Map<String, Object> getPrompt(@RequestBody Map<String, Object> body) {
        String name = (String) body.get("name");
        @SuppressWarnings("unchecked")
        Map<String, String> args = (Map<String, String>) body.getOrDefault("arguments", Map.of());

        String rendered = promptRegistry.render(name, args);
        return Map.of("messages", List.of(
            Map.of("role", "user", "content", Map.of("type", "text", "text", rendered))
        ));
    }

    // ===== THINKING =====
    @PostMapping("/thinking")
    public Map<String, Object> thinking(@RequestBody Map<String, String> body) {
        log.info("🧠 Thinking — domaine: {}", body.getOrDefault("domain", "général"));

        ThinkingResult result = thinkingService.analyze(
            body.get("question"),
            body.getOrDefault("context",  ""),
            body.getOrDefault("domain",   null)
        );

        return Map.of(
            "thinking",     result.getThinking()  != null ? result.getThinking() : "",
            "response",     result.getResponse(),
            "model",        result.getModel(),
            "duration_ms",  result.getDurationMs()
        );
    }

    // ===== HEALTH =====
    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
            "status",        "UP",
            "server",        "mcp-gestion-server",
            "llm",           "ollama",
            "tools_count",   toolRegistry.listTools().size(),
            "prompts_count", promptRegistry.listPrompts().size(),
            "domains",       List.of("abonnement","client","plan","paiement","facturation","notification"),
            "tools_map",     toolRegistry.toolsByDomain()
        );
    }

    // ===== HELPER =====
    private McpResponse executeThinking(JsonNode args) {
        ThinkingResult result = thinkingService.analyze(
            args.get("question").asText(),
            args.has("context") ? args.get("context").asText() : "",
            args.has("domain")  ? args.get("domain").asText()  : null
        );
        return McpResponse.builder()
            .content(List.of(
                McpResponse.Content.builder().type("text")
                    .text("🧠 **Raisonnement :**\n" + result.getThinking()).build(),
                McpResponse.Content.builder().type("text")
                    .text("💬 **Réponse :**\n" + result.getResponse()).build(),
                McpResponse.Content.builder().type("text")
                    .text("📊 Modèle : %s | Durée : %dms"
                        .formatted(result.getModel(), result.getDurationMs())).build()
            ))
            .isError(false)
            .build();
    }
}
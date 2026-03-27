package com.gestion.mcpserverservice.mcp.tools;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.mcpserverservice.mcp.dto.McpResponse;
import com.gestion.mcpserverservice.mcp.dto.ToolDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
public abstract class BaseAbstractTool implements McpTool{

    protected final WebClient servicesClient;
    protected final ObjectMapper objectMapper;

    protected BaseAbstractTool(WebClient servicesClient, ObjectMapper objectMapper) {
        this.servicesClient = servicesClient;
        this.objectMapper   = objectMapper;
    }

    protected McpResponse doGet(String url) {
        try {
            String result = servicesClient.get().uri(url)
                    .retrieve().bodyToMono(String.class).block();
            return McpResponse.success(result);
        } catch (Exception e) {
            log.error("GET {} failed: {}", url, e.getMessage());
            return McpResponse.error(e.getMessage());
        }
    }

    protected McpResponse doPost(String url, Object body) {
        try {
            String result = servicesClient.post().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
            return McpResponse.success(result);
        } catch (Exception e) {
            log.error("POST {} failed: {}", url, e.getMessage());
            return McpResponse.error(e.getMessage());
        }
    }

    protected McpResponse doPatch(String url, Object body) {
        try {
            String result = servicesClient.patch().uri(url)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
            return McpResponse.success(result);
        } catch (Exception e) {
            log.error("PATCH {} failed: {}", url, e.getMessage());
            return McpResponse.error(e.getMessage());
        }
    }

    protected McpResponse doDelete(String url) {
        try {
            servicesClient.delete().uri(url)
                    .retrieve().bodyToMono(Void.class).block();
            return McpResponse.success("Suppression effectuée");
        } catch (Exception e) {
            log.error("DELETE {} failed: {}", url, e.getMessage());
            return McpResponse.error(e.getMessage());
        }
    }

    protected JsonNode schema(String json) {
        try {
            return objectMapper.readTree(json);
        } catch (Exception e) {
            throw new RuntimeException("Schema JSON invalide : " + e.getMessage());
        }
    }

    protected ToolDefinition buildDefinition(String name, String description, String schemaJson) {
        return ToolDefinition.builder()
                .name(name)
                .description(description)
                .inputSchema(schema(schemaJson))
                .build();
    }
}

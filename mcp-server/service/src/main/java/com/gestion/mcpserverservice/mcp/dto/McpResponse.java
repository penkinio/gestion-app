package com.gestion.mcpserverservice.mcp.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class McpResponse {
    private List<Content> content;
    private boolean isError;


    @Data
    @Builder
    public static class Content {
        private String type;
        private String text;
    }

    public static McpResponse success(String text) {
        return McpResponse.builder()
                .content(List.of(Content.builder().type("text").text(text).build()))
                .isError(false)
                .build();
    }

    public static McpResponse error(String message) {
        return McpResponse.builder()
                .content(List.of(Content.builder().type("text")
                        .text("❌ Erreur : " + message).build()))
                .isError(true)
                .build();
    }
}

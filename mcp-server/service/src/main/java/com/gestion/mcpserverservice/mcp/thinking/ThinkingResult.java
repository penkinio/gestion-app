package com.gestion.mcpserverservice.mcp.thinking;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ThinkingResult {
    private String  thinking;     // raisonnement interne du modèle
    private String  response;     // réponse finale
    private String  model;        // modèle utilisé
    private Long    durationMs;   // durée totale
}

package com.gestion.mcpserverservice.mcp.prompts.plan;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RecommenderPlanPrompt implements McpPrompt {
    @Override public String getName()        { return "recommander_plan"; }
    @Override public String getDescription() { return "Recommande le meilleur plan pour un client"; }
    @Override public String getDomain()      { return "plan"; }

    @Override
    public String render(Map<String, String> args) {
        return """
            Recommande le plan le plus adapté pour le client %s.
            1. 🔎 Analyse des besoins et de l'usage actuel
            2. ✅ Plan recommandé avec justification détaillée
            3. 💰 Impact financier (client et entreprise)
            4. 🔄 Plans alternatifs avec comparatif
            5. 📅 Timing optimal pour la migration
            """.formatted(args.getOrDefault("clientId", "N/A"));
    }
}
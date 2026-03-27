package com.gestion.mcpserverservice.mcp.prompts.abonnement;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class DetecterRisquesPrompt implements McpPrompt {
    @Override public String getName()        { return "detecter_risques"; }
    @Override public String getDescription() { return "Détecte les abonnements à risque"; }
    @Override public String getDomain()      { return "abonnement"; }

    @Override
    public String render(Map<String, String> args) {
        return """
            Identifie les abonnements à risque (seuil : %s/100).
            Pour chaque abonnement à risque :
            1. 🆔 ID et client concerné
            2. 📉 Score de risque calculé
            3. 🚨 Signaux d'alarme (retards, réclamations, baisse usage)
            4. 🛡️ Actions de rétention recommandées
            """.formatted(args.getOrDefault("seuil", "70"));
    }
}

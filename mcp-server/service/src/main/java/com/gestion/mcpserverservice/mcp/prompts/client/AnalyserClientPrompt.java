package com.gestion.mcpserverservice.mcp.prompts.client;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AnalyserClientPrompt implements McpPrompt {
    @Override public String getName()        { return "analyser_client"; }
    @Override public String getDescription() { return "Analyse complète du profil client"; }
    @Override public String getDomain()      { return "client"; }

    @Override
    public String render(Map<String, String> args) {
        return """
            Analyse le profil complet du client %s.
            1. 👤 Résumé (ancienneté, abonnements actifs, historique)
            2. 💰 Valeur client — LTV estimé et potentiel
            3. 📊 Historique paiements et incidents
            4. 🎯 Opportunités upsell / cross-sell
            5. ⚠️  Risques identifiés et actions préventives
            """.formatted(args.getOrDefault("clientId", "N/A"));
    }
}
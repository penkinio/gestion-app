package com.gestion.mcpserverservice.mcp.prompts.abonnement;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AnalyserAbonnementPrompt implements McpPrompt {
    @Override
    public String getName() {
        return "analyser_abonnement";
    }

    @Override
    public String getDescription() {
        return "Analyse complète d'un abonnement";
    }

    @Override
    public String getDomain() {
        return "abonnement";
    }

    @Override
    public String render(Map<String, String> args) {
        return """
            Analyse l'abonnement %s. %s
            1. 📋 Résumé (statut, plan, fréquence, dates)
            2. ⚠️  Risques (retards, résiliation imminente, impayés)
            3. 💡 Recommandations d'actions prioritaires
            4. ⭐ Score de fidélité (0-100) avec justification
            """.formatted(
                args.getOrDefault("abonnementId", "N/A"),
                args.containsKey("contexte") ? "Contexte : " + args.get("contexte") : "");
    }
}
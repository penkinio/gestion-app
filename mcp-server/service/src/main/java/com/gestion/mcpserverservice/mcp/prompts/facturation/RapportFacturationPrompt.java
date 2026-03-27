package com.gestion.mcpserverservice.mcp.prompts.facturation;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RapportFacturationPrompt implements McpPrompt {
    @Override public String getName()        { return "rapport_facturation"; }
    @Override public String getDescription() { return "Rapport complet de facturation"; }
    @Override public String getDomain()      { return "facturation"; }

    @Override
    public String render(Map<String, String> args) {
        return """
            Génère le rapport de facturation pour la période %s.
            1. 💵 Chiffre d'affaires total facturé
            2. 📋 Répartition par plan et fréquence
            3. 🔴 Factures impayées et relances nécessaires
            4. 📉 Avoirs et remises accordés
            5. 📊 Comparaison avec la période précédente
            6. 🎯 Prévisions de la prochaine période
            """.formatted(args.getOrDefault("periode", "période courante"));
    }
}
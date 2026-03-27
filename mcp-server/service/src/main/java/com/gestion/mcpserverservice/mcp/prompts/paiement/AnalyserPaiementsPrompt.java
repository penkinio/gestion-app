package com.gestion.mcpserverservice.mcp.prompts.paiement;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class AnalyserPaiementsPrompt implements McpPrompt {
    @Override public String getName()        { return "analyser_paiements"; }
    @Override public String getDescription() { return "Analyse les paiements d'une période"; }
    @Override public String getDomain()      { return "paiement"; }

    @Override
    public String render(Map<String, String> args) {
        return """
            Analyse les paiements de la période %s.
            1. 📊 Taux succès / échec par méthode
            2. 💳 Répartition par canal de paiement
            3. ⚠️  Incidents (rejets, litiges, fraudes potentielles)
            4. 📈 Tendances et anomalies détectées
            5. 🎯 Recommandations pour améliorer le taux de recouvrement
            """.formatted(args.getOrDefault("periode", "période courante"));
    }
}
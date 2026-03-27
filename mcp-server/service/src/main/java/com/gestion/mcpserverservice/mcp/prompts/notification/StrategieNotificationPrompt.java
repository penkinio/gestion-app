package com.gestion.mcpserverservice.mcp.prompts.notification;

import com.gestion.mcpserverservice.mcp.prompts.McpPrompt;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class StrategieNotificationPrompt implements McpPrompt {
    @Override public String getName()        { return "strategie_notification"; }
    @Override public String getDescription() { return "Définit la stratégie de notification optimale"; }
    @Override public String getDomain()      { return "notification"; }

    @Override
    public String render(Map<String, String> args) {
        return """
            Définis la stratégie de notification optimale pour : %s.
            1. 📬 Canaux recommandés (EMAIL / SMS / PUSH) par priorité
            2. ⏰ Timing optimal des envois (heure, fréquence)
            3. 📝 Contenu et ton recommandés par segment
            4. 🔄 Séquence de relances en cas de non-réponse
            5. 📊 KPIs à suivre (ouverture, clic, conversion)
            """.formatted(args.getOrDefault("segment", "tous les clients"));
    }
}
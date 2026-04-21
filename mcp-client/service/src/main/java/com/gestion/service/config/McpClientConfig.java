package com.gestion.service.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpClientConfig {

    // ✅ OllamaChatModel est auto-configuré via application.yml
    // Ne pas le recréer manuellement → évite le conflit RetryListener
    @Bean
    public ChatClient chatClient(
            OllamaChatModel chatModel,
            SyncMcpToolCallbackProvider mcpToolCallbackProvider
    ) {
        return ChatClient.builder(chatModel)
                .defaultSystem("""
                        Tu es un assistant intelligent pour GestionApp.
                        Tu as accès à 6 domaines métier via des tools :
                        🔵 ABONNEMENT  — lifecycle, statuts, renouvellements
                        🟢 CLIENT      — profils, coordonnées, historique
                        🟡 PLAN        — offres tarifaires, comparaisons
                        🔴 PAIEMENT    — transactions, recouvrement, statistiques
                        🟣 FACTURATION — factures, rapports, avoirs
                        🟠 NOTIFICATION — communications, campagnes, engagement
                        🧠 THINKING    — analyse stratégique approfondie
                        
                        Utilise les tools appropriés. Réponds toujours en français.
                        """)
                .defaultTools(mcpToolCallbackProvider.getToolCallbacks())
                .build();
    }
}
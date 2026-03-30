package com.gestion.service.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpClientConfig {

    @Bean
    public OllamaApi ollamaApi(@Value("${spring.ai.ollama.base-url}") String ollamaUrl) {
        return OllamaApi.builder()
                .baseUrl(ollamaUrl)
                .build();
    }

    @Bean
    public ChatModel chatModel(
            OllamaApi ollamaApi,
            @Value("${spring.ai.ollama.chat.model}") String chatModelName
    ) {
        return OllamaChatModel.builder()
                .ollamaApi(ollamaApi)
                .defaultOptions(OllamaChatOptions.builder()
                        .model(chatModelName)
                        .build())
                .build();
    }

    /**
     * ChatClient principal avec tous les tools MCP injectés automatiquement.
     * Spring AI enregistre les tools exposés par mcp-server via SSE.
     */
    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            SyncMcpToolCallbackProvider mcpToolCallbackProvider
    ) {
        return builder
                .defaultSystem("""
                        Tu es un assistant intelligent pour l'application de gestion GestionApp.
                        Tu as accès à 6 domaines métier via des tools :

                        🔵 ABONNEMENT  — lifecycle, statuts, renouvellements
                        🟢 CLIENT      — profils, coordonnées, historique
                        🟡 PLAN        — offres tarifaires, comparaisons
                        🔴 PAIEMENT    — transactions, recouvrement, statistiques
                        🟣 FACTURATION — factures, rapports, avoirs
                        🟠 NOTIFICATION — communications, campagnes, engagement
                        🧠 THINKING    — analyse stratégique approfondie

                        Utilise les tools appropriés pour répondre avec précision.
                        Raisonne étape par étape. Réponds toujours en français.
                        Si plusieurs tools sont nécessaires, enchaîne-les intelligemment.
                        """)
                .defaultToolCallbacks(mcpToolCallbackProvider.getToolCallbacks())
                .build();
    }
}
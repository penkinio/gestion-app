package com.gestion.mcpserverservice.mcp.tools.paiement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.mcpserverservice.mcp.dto.McpResponse;
import com.gestion.mcpserverservice.mcp.dto.ToolDefinition;
import com.gestion.mcpserverservice.mcp.tools.BaseAbstractTool;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CreatePaiementTool extends BaseAbstractTool {
    @Value("${mcp.services.paiement-url}") private String baseUrl;

    public CreatePaiementTool(@Qualifier("servicesWebClient") WebClient wc, ObjectMapper m) { super(wc, m); }

    @Override public String getName() {
        return "create_paiement";
    }

    @Override public String getDomain() {
        return "paiement";
    }

    @Override
    public ToolDefinition getDefinition() {
        return ToolDefinition.builder()
            .name(getName())
            .description("Enregistre un nouveau paiement")
            .inputSchema(schema("""
                {
                  "type":"object",
                  "properties":{
                    "abonnementId": {"type":"string"},
                    "montant":      {"type":"number"},
                    "devise":       {"type":"string","default":"EUR"},
                    "methode":      {"type":"string","enum":["CARTE","VIREMENT","PRELEVEMENT"]},
                    "datePaiement": {"type":"string"}
                  },
                  "required":["abonnementId","montant","methode"]
                }
                """))
            .build();
    }

    @Override
    public McpResponse execute(JsonNode args) {
        return doPost(baseUrl + "/api/paiements", args);
    }
}
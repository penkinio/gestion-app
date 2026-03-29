package com.gestion.mcpserver.tools;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClientTools {

    private final WebClient.Builder webClientBuilder;

    @Value("${mcp.services.client-url}")
    private String baseUrl;

    @Tool(name = "get_client",
            description = "Récupère un client par son UUID depuis le domaine Client")
    public String getClient(
            @ToolParam(description = "UUID du client") String id
    ) {
        log.info("🟢 get_client id={}", id);
        try {
            return webClientBuilder.build()
                    .get().uri(baseUrl + "/api/clients/" + id)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("get_client", e);
        }
    }

    @Tool(name = "list_clients",
            description = "Liste les clients avec recherche et pagination")
    public String listClients(
            @ToolParam(description = "Recherche par nom ou email (optionnel)") String search,
            @ToolParam(description = "Filtrer par actif/inactif (optionnel)") Boolean actif,
            @ToolParam(description = "Numéro de page (défaut: 1)") Integer page,
            @ToolParam(description = "Taille de la page (défaut: 10)") Integer pageSize
    ) {
        log.info("🟢 list_clients search={}", search);
        try {
            StringBuilder url = new StringBuilder(baseUrl + "/api/clients?");
            if (search != null) url.append("search=").append(search).append("&");
            if (actif != null) url.append("actif=").append(actif).append("&");
            url.append("page=").append(page != null ? page : 1).append("&");
            url.append("pageSize=").append(pageSize != null ? pageSize : 10);
            return webClientBuilder.build()
                    .get().uri(url.toString())
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("list_clients", e);
        }
    }

    @Tool(name = "create_client",
            description = "Crée un nouveau client dans le domaine Client")
    public String createClient(
            @ToolParam(description = "Nom complet du client") String nom,
            @ToolParam(description = "Adresse email du client") String email,
            @ToolParam(description = "Numéro de téléphone (optionnel)") String telephone,
            @ToolParam(description = "Adresse postale (optionnel)") String adresse
    ) {
        log.info("🟢 create_client nom={} email={}", nom, email);
        try {
            Map<String, Object> body = new java.util.HashMap<>();
            body.put("nom", nom);
            body.put("email", email);
            if (telephone != null) body.put("telephone", telephone);
            if (adresse != null) body.put("adresse", adresse);
            return webClientBuilder.build()
                    .post().uri(baseUrl + "/api/clients")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("create_client", e);
        }
    }

    @Tool(name = "update_client",
            description = "Met à jour les informations d'un client")
    public String updateClient(
            @ToolParam(description = "UUID du client à modifier") String id,
            @ToolParam(description = "Nouveau nom (optionnel)") String nom,
            @ToolParam(description = "Nouvel email (optionnel)") String email,
            @ToolParam(description = "Nouveau téléphone (optionnel)") String telephone
    ) {
        log.info("🟢 update_client id={}", id);
        try {
            Map<String, Object> body = new java.util.HashMap<>();
            if (nom != null) body.put("nom", nom);
            if (email != null) body.put("email", email);
            if (telephone != null) body.put("telephone", telephone);
            return webClientBuilder.build()
                    .put().uri(baseUrl + "/api/clients/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(body)
                    .retrieve().bodyToMono(String.class).block();
        } catch (Exception e) {
            return error("update_client", e);
        }
    }

    private String error(String tool, Exception e) {
        return "{\"error\":\"" + tool + " failed: " + e.getMessage() + "\"}";
    }
}
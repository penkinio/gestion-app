package com.gestion.ventes.interfaces.rest.controller;

import com.gestion.ventes.application.commands.PasserCommandeCommand;
import com.gestion.ventes.application.handlers.CommandeClientHandler;
import com.gestion.ventes.infrastructure.persistence.mapper.CommandeClientMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/commandes")
@RequiredArgsConstructor
@Tag(name = "Ventes - Commandes clients")
public class CommandeClientController {
    private final CommandeClientHandler handler;
    private final CommandeClientMapper mapper;

    @PostMapping
    @Operation(summary = "Passer une nouvelle commande")
    public ResponseEntity<Void> passer(@Valid @RequestBody PasserCommandeCommand cmd) {
        var id = handler.passer(cmd);
        return ResponseEntity.created(URI.create("/api/v1/commandes/" + id)).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une commande")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Commandes d un client")
    public ResponseEntity<?> getByClient(@PathVariable UUID clientId) {
        return ResponseEntity.ok(mapper.findByClient(clientId));
    }
}

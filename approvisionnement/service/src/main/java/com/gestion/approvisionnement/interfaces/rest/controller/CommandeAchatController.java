package com.gestion.approvisionnement.interfaces.rest.controller;

import com.gestion.approvisionnement.application.commands.CreerCommandeAchatCommand;
import com.gestion.approvisionnement.application.handlers.CommandeAchatHandler;
import com.gestion.approvisionnement.infrastructure.persistence.mapper.CommandeAchatMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/commandes-achat")
@RequiredArgsConstructor
@Tag(name = "Approvisionnement - Commandes achat")
public class CommandeAchatController {
    private final CommandeAchatHandler handler;
    private final CommandeAchatMapper mapper;

    @PostMapping
    @Operation(summary = "Creer une commande achat")
    public ResponseEntity<Void> creer(@Valid @RequestBody CreerCommandeAchatCommand cmd) {
        var id = handler.creer(cmd);
        return ResponseEntity.created(URI.create("/api/v1/commandes-achat/" + id)).build();
    }


    @PostMapping("/{id}/envoyer")
    @Operation(summary = "Envoyer la commande au fournisseur")
    public ResponseEntity<Void> envoyer(@PathVariable UUID id) {
        handler.envoyer(id);
        return ResponseEntity.ok().build();
    }


    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une commande achat")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }


    @GetMapping("/statut/{statut}")
    @Operation(summary = "Commandes par statut")
    public ResponseEntity<?> getByStatut(@PathVariable String statut) {
        return ResponseEntity.ok(mapper.findByStatut(statut));
    }
}

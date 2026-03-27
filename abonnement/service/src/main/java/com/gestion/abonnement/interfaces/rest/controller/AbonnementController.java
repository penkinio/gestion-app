package com.gestion.abonnement.interfaces.rest.controller;

import com.gestion.abonnement.application.commands.SouscrireCommand;
import com.gestion.abonnement.application.handlers.AbonnementHandler;
import com.gestion.abonnement.domain.services.MRRCalculationService;
import com.gestion.abonnement.infrastructure.persistence.mapper.AbonnementMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/abonnements")
@RequiredArgsConstructor
@Tag(name = "Abonnement - Souscriptions")
public class AbonnementController {
    private final AbonnementHandler handler;
    private final AbonnementMapper mapper;
    private final MRRCalculationService mrrService;

    @PostMapping
    @Operation(summary = "Souscrire a un plan")
    public ResponseEntity<Void> souscrire(@Valid @RequestBody SouscrireCommand cmd) {
        var id = handler.souscrire(cmd);
        return ResponseEntity.created(URI.create("/api/v1/abonnements/" + id)).build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Resilier un abonnement")
    public ResponseEntity<Void> resilier(@PathVariable UUID id, @RequestParam String motif) {
        handler.resilier(id, motif);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Abonnements d un client")
    public ResponseEntity<?> getByClient(@PathVariable UUID clientId) {
        return ResponseEntity.ok(mapper.findByClient(clientId));
    }

    @GetMapping("/actifs")
    @Operation(summary = "Tous les abonnements actifs")
    public ResponseEntity<?> getActifs() {
        return ResponseEntity.ok(mapper.findByStatut("ACTIF"));
    }

    @GetMapping("/mrr")
    @Operation(summary = "MRR global")
    public ResponseEntity<?> getMRR() {
        return ResponseEntity.ok(mrrService.calculerMRRGlobal());
    }
}

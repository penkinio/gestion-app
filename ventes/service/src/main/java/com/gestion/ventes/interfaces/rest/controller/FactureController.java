package com.gestion.ventes.interfaces.rest.controller;

import com.gestion.ventes.application.handlers.FactureHandler;
import com.gestion.ventes.infrastructure.persistence.mapper.FactureMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/factures")
@RequiredArgsConstructor
@Tag(name = "Ventes - Facturation")
public class FactureController {
    private final FactureHandler handler;
    private final FactureMapper mapper;

    @GetMapping("/en-retard")
    @Operation(summary = "Factures en retard de paiement")
    public ResponseEntity<?> getEnRetard() {
        return ResponseEntity.ok(mapper.findEnRetard());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir une facture")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/paiements")
    @Operation(summary = "Enregistrer un paiement")
    public ResponseEntity<Void> enregistrerPaiement(@PathVariable UUID id,
                                                    @RequestParam BigDecimal montant, @RequestParam String mode, @RequestParam String reference) {
        handler.enregistrerPaiement(id, montant, mode, reference);
        return ResponseEntity.ok().build();
    }
}

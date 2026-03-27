package com.gestion.approvisionnement.interfaces.rest.controller;

import com.gestion.approvisionnement.infrastructure.persistence.mapper.FournisseurMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/v1/fournisseurs")
@RequiredArgsConstructor
@Tag(name = "Approvisionnement - Fournisseurs")
public class FournisseurController {
    private final FournisseurMapper mapper;

    @GetMapping
    @Operation(summary = "Lister tous les fournisseurs actifs")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(mapper.findAllActifs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un fournisseur par ID")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/produit/{produitId}")
    @Operation(summary = "Fournisseurs d un produit")
    public ResponseEntity<?> getByProduit(@PathVariable UUID produitId) {
        return ResponseEntity.ok(mapper.findByProduit(produitId));
    }
}

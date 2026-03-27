package com.gestion.inventaire.interfaces.rest.controller;

import com.gestion.inventaire.application.commands.*;
import com.gestion.inventaire.application.handlers.StockCommandHandler;
import com.gestion.inventaire.infrastructure.persistence.mapper.StockMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stocks")
@RequiredArgsConstructor
@Tag(name = "Inventaire - Stocks")
public class StockController {
    private final StockCommandHandler commandHandler;
    private final StockMapper stockMapper;

    @PostMapping("/entree")
    @Operation(summary = "Enregistrer une entree de stock")
    public ResponseEntity<Void> entrer(@Valid @RequestBody EntrerStockCommand cmd) {
        commandHandler.entrer(cmd);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/sortie")
    @Operation(summary = "Enregistrer une sortie de stock")
    public ResponseEntity<Void> sortir(@Valid @RequestBody SortirStockCommand cmd) {
        commandHandler.sortir(cmd);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/produit/{produitId}")
    @Operation(summary = "Stock d un produit sur tous emplacements")
    public ResponseEntity<?> getByProduit(@PathVariable UUID produitId) {
        return ResponseEntity.ok(stockMapper.findByProduit(produitId));
    }

    @GetMapping("/alertes")
    @Operation(summary = "Produits en alerte de rupture")
    public ResponseEntity<?> getAlertes() {
        return ResponseEntity.ok(stockMapper.findEnAlerte());
    }

    @GetMapping("/ruptures")
    @Operation(summary = "Produits en rupture totale")
    public ResponseEntity<?> getRuptures() {
        return ResponseEntity.ok(stockMapper.findEnRupture());
    }
}

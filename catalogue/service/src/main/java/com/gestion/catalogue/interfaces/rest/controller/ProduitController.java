package com.gestion.catalogue.interfaces.rest.controller;

import com.gestion.catalogue.application.commands.CreerProduitCommand;
import com.gestion.catalogue.application.commands.ModifierPrixCommand;
import com.gestion.catalogue.application.handlers.CreerProduitHandler;
import com.gestion.catalogue.domain.repositories.ProduitRepository;
import com.gestion.catalogue.domain.valueobjects.Reference;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/produits")
@RequiredArgsConstructor
@Tag(name = "Catalogue - Produits", description = "Gestion du referentiel produits")
public class ProduitController {

    private final CreerProduitHandler creerProduitHandler;
    private final ProduitRepository produitRepository;

    @PostMapping
    @Operation(summary = "Creer un nouveau produit")
    public ResponseEntity<Void> creer(@Valid @RequestBody CreerProduitCommand cmd) {
        var id = creerProduitHandler.handle(cmd);
        return ResponseEntity.created(URI.create("/api/v1/produits/" + id)).build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un produit par son ID")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return produitRepository.trouverParId(new com.gestion.catalogue.domain.valueobjects.ProduitId(id))
            .map(p -> ResponseEntity.ok().body(p))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/reference/{reference}")
    @Operation(summary = "Obtenir un produit par sa reference")
    public ResponseEntity<?> getByReference(@PathVariable String reference) {
        return produitRepository.trouverParReference(Reference.of(reference))
            .map(p -> ResponseEntity.ok().body(p))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "Rechercher des produits")
    public ResponseEntity<?> search(@RequestParam(required = false) String nom,
                                    @RequestParam(required = false) UUID categorieId) {
        if (nom != null) return ResponseEntity.ok(produitRepository.rechercherParNom(nom));
        if (categorieId != null) return ResponseEntity.ok(produitRepository.rechercherParCategorie(categorieId));
        return ResponseEntity.badRequest().build();
    }
}

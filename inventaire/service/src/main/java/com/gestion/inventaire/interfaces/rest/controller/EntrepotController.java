package com.gestion.inventaire.interfaces.rest.controller;

import com.gestion.inventaire.infrastructure.persistence.mapper.EntrepotMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/entrepots")
@RequiredArgsConstructor
@Tag(name = "Inventaire - Entrepots")
public class EntrepotController {
    private final EntrepotMapper mapper;

    @GetMapping
    @Operation(summary = "Lister tous les entrepots")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(mapper.findAll());
    }

    @GetMapping("/{id}/emplacements")
    @Operation(summary = "Emplacements d un entrepot")
    public ResponseEntity<?> getEmplacements(@PathVariable UUID id) {
        return ResponseEntity.ok(mapper.findEmplacements(id));
    }
}

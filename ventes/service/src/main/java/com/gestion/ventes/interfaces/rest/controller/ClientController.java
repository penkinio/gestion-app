package com.gestion.ventes.interfaces.rest.controller;

import com.gestion.ventes.infrastructure.persistence.mapper.ClientMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Ventes - Clients")
public class ClientController {
    private final ClientMapper mapper;

    @GetMapping
    @Operation(summary = "Lister tous les clients actifs")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(mapper.findAllActifs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un client par ID")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}

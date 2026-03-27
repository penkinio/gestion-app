package com.gestion.abonnement.interfaces.rest.controller;

import com.gestion.abonnement.infrastructure.persistence.mapper.PlanAbonnementMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
@Tag(name = "Abonnement - Plans")
public class PlanAbonnementController {
    private final PlanAbonnementMapper mapper;

    @GetMapping
    @Operation(summary = "Lister tous les plans actifs")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(mapper.findAll());
    }


    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un plan par ID")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}

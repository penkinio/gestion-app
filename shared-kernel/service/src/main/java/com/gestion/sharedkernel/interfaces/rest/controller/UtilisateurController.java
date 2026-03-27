package com.gestion.sharedkernel.interfaces.rest.controller;

import com.gestion.sharedkernel.application.handlers.UtilisateurQueryHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/utilisateurs")
@RequiredArgsConstructor
@Tag(name = "Shared Kernel - Utilisateurs")
public class UtilisateurController {
    private final UtilisateurQueryHandler handler;

    @GetMapping
    @Operation(summary = "Lister tous les utilisateurs actifs")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(handler.findAllActifs());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtenir un utilisateur par ID")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        return handler.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Obtenir un utilisateur par email")
    public ResponseEntity<?> getByEmail(@PathVariable String email) {
        return handler.findByEmail(email).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}

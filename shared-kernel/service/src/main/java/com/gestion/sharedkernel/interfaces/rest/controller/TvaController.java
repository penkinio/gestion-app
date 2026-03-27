package com.gestion.sharedkernel.interfaces.rest.controller;

import com.gestion.sharedkernel.infrastructure.persistence.mapper.TvaMapper;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tva")
@RequiredArgsConstructor
@Tag(name = "Shared Kernel - TVA")
public class TvaController {
    private final TvaMapper mapper;

    @GetMapping
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(mapper.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Integer id) {
        return mapper.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}

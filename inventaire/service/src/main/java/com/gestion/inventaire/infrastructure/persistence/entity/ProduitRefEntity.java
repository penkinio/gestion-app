package com.gestion.inventaire.infrastructure.persistence.entity;

import lombok.Data;

import java.util.UUID;

@Data
public class ProduitRefEntity {
    private UUID id;
    private String reference, nom, unite;
}

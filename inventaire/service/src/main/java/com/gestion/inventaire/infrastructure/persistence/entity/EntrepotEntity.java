package com.gestion.inventaire.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class EntrepotEntity {
    private UUID id;
    private String nom;
    private String adresse;
    private String codePostal;
    private String ville;
    private BigDecimal surfaceM2;
    private boolean actif;
}

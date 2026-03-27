package com.gestion.inventaire.infrastructure.persistence.entity;

import lombok.Data;

import java.util.UUID;

@Data
public class EmplacementEntity {
    private UUID id;
    private UUID entrepotId;
    private String code;
    private String description;
    private String typeEmplacement;
    private boolean actif;
}

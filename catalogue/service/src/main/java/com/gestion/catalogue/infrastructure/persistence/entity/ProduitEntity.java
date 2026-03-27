package com.gestion.catalogue.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;


@Data
public class ProduitEntity {
    private UUID id;
    private String reference;
    private String nom;
    private String description;
    private UUID categorieId;
    private Integer tvaId;
    private BigDecimal prixAchatHt;
    private BigDecimal prixVenteHt;
    private String unite;
    private BigDecimal poidsKg;
    private String codeEan;
    private boolean actif;
    private int version;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}

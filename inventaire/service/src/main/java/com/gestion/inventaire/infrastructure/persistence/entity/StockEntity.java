package com.gestion.inventaire.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class StockEntity {
    private UUID id;
    private UUID produitId;
    private UUID emplacementId;
    private BigDecimal quantite;
    private BigDecimal quantiteMin;
    private BigDecimal quantiteMax;
    private BigDecimal reservee;
    private String unite;
    private OffsetDateTime updatedAt;
}

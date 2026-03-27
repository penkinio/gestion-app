package com.gestion.inventaire.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class MouvementStockEntity {
    private UUID id;
    private UUID produitId;
    private UUID emplacementSrcId;
    private UUID emplacementDstId;
    private BigDecimal quantite;
    private String typeMouvement;
    private String referenceDoc;
    private String origineService;
    private String notes;
    private UUID effectuePar;
    private OffsetDateTime dateMouvement;
}

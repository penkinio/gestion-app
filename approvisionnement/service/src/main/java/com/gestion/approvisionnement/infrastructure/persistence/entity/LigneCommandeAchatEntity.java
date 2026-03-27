package com.gestion.approvisionnement.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;


@Data
public class LigneCommandeAchatEntity {
    private UUID id;
    private UUID commandeAchatId;
    private UUID produitId;
    private BigDecimal quantiteCommandee;
    private BigDecimal prixUnitaireHt;
    private BigDecimal quantiteRecue;
    private String statutLigne;
}

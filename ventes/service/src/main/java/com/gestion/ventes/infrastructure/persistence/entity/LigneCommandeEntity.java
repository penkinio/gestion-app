package com.gestion.ventes.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class LigneCommandeEntity {
    private UUID id, commandeClientId, produitId;
    private String nomProduit;
    private BigDecimal quantite, prixUnitaireHt, tauxTva, remisePct;
}

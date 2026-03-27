package com.gestion.approvisionnement.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class CommandeAchatEntity {
    private UUID id;
    private String numero;
    private UUID fournisseurId;
    private UUID creePar;
    private OffsetDateTime dateCommande;
    private LocalDate dateLivraisonPrevue;
    private LocalDate dateLivraisonReelle;
    private String statut;
    private BigDecimal montantHt;
    private BigDecimal montantTtc;
    private String notes;
}

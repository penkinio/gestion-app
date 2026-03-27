package com.gestion.abonnement.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class PaiementAbonnementEntity {
    private UUID id, abonnementId;
    private LocalDate datePaiement, datePeriodeDebut, datePeriodeFin;
    private BigDecimal montant;
    private String statut, modePaiement, reference;
    private int tentativeNum;
    private OffsetDateTime createdAt;
}

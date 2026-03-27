package com.gestion.abonnement.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;


@Data
public class AbonnementEntity {
    private UUID id, clientId, planId;
    private String numero, statut, frequence;
    private LocalDate dateDebut, dateFin, prochaineFacturation;
    private BigDecimal montantPeriodicite, promoPct;
    private boolean renouvellementAuto;
    private int nbEchecsPaiement;
    private OffsetDateTime createdAt, updatedAt;
}

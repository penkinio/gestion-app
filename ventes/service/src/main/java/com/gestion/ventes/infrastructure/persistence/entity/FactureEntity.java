package com.gestion.ventes.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class FactureEntity {
    private UUID id;
    private String numero;
    private UUID commandeClientId, clientId;
    private LocalDate dateEmission, dateEcheance;
    private BigDecimal montantHt, montantTva, montantTtc;
    private String statut;
    private OffsetDateTime createdAt;
}

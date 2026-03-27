package com.gestion.ventes.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class PaiementEntity {
    private UUID id, factureId;
    private LocalDate datePaiement;
    private BigDecimal montant;
    private String modePaiement, reference;
    private OffsetDateTime createdAt;
}

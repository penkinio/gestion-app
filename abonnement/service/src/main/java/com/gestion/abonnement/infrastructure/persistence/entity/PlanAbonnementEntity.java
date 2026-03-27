package com.gestion.abonnement.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;


@Data
public class PlanAbonnementEntity {
    private UUID id;
    private String code, nom, description, niveauSupport;
    private BigDecimal prixMensuel, prixAnnuel;
    private Integer dureeJours, nbUtilisateursMax, espaceStockageGo;
    private boolean actif;
}

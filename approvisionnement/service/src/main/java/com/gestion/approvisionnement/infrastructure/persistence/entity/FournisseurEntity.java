package com.gestion.approvisionnement.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;


@Data
public class FournisseurEntity {
    private UUID id;
    private String nom, email, telephone, adresse, codePostal, ville, pays;
    private String siret, iban, conditionsPaiement;
    private Integer delaiPaiementJours;
    private BigDecimal scoreEvaluation;
    private boolean actif;
}

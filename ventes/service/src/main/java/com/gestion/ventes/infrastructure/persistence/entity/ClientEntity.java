package com.gestion.ventes.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;


@Data
public class ClientEntity {
    private UUID id;
    private String nom, prenom, email, telephone, adresse, codePostal, ville, pays;
    private String siret, tvaintracom, typeClient;
    private BigDecimal remisePct, plafondCredit, soldeDu;
    private boolean actif;
}

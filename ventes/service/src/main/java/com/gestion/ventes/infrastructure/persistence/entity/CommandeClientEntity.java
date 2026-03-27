package com.gestion.ventes.infrastructure.persistence.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class CommandeClientEntity {
    private UUID id;
    private String numero;
    private UUID clientId;
    private OffsetDateTime dateCommande;
    private LocalDate dateLivraisonSouhaitee, dateLivraisonReelle;
    private String statut, adresseLivraison, notes;
}

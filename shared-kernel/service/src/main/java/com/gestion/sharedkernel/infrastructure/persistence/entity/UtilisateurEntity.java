package com.gestion.sharedkernel.infrastructure.persistence.entity;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class UtilisateurEntity {
    private UUID id;
    private String nom, prenom, email, role, motDePasseHash;
    private boolean actif;
    private OffsetDateTime derniereConnexion, createdAt, updatedAt;
}

package com.gestion.sharedkernel.domain.aggregates;

import com.gestion.sharedkernel.domain.valueobjects.Email;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Utilisateur {
    public enum Role {ADMIN, GESTIONNAIRE_STOCK, COMMERCIAL, COMPTABLE, VENDEUR}

    private final UUID id;
    private String nom, prenom;
    private Email email;
    private Role role;
    private boolean actif;

    public static Utilisateur creer(String nom, String prenom, String email, Role role) {
        return new Utilisateur(UUID.randomUUID(), nom, prenom, Email.of(email), role, true);
    }

    public static Utilisateur reconstituer(UUID id, String nom, String prenom, String email, String role, boolean actif) {
        return new Utilisateur(id, nom, prenom, Email.of(email), Role.valueOf(role), actif);
    }

    private Utilisateur(UUID id, String nom, String prenom, Email email, Role role, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.role = role;
        this.actif = actif;
    }

    public void changerRole(Role r) {
        this.role = r;
    }

    public void desactiver() {
        this.actif = false;
    }
}

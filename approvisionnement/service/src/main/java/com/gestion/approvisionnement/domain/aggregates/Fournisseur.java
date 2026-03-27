package com.gestion.approvisionnement.domain.aggregates;

import com.gestion.approvisionnement.domain.valueobjects.*;
import lombok.Getter;

import java.util.*;


@Getter
public class Fournisseur {
    private final UUID id;
    private String nom;
    private String email;
    private Siret siret;
    private ConditionsPaiement conditions;
    private boolean actif;
    private final List<ContactFournisseur> contacts = new ArrayList<>();

    public static Fournisseur creer(String nom, String email, String siret, int delaiPaiement, String modalite) {
        return new Fournisseur(UUID.randomUUID(), nom, email, Siret.of(siret),
                ConditionsPaiement.of(delaiPaiement, modalite), true);
    }

    public static Fournisseur reconstituer(UUID id, String nom, String email, String siret,
                                           int delai, String modalite, boolean actif) {
        return new Fournisseur(id, nom, email, Siret.of(siret), ConditionsPaiement.of(delai, modalite), actif);
    }

    private Fournisseur(UUID id, String nom, String email, Siret siret, ConditionsPaiement cp, boolean actif) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.siret = siret;
        this.conditions = cp;
        this.actif = actif;
    }

    public void ajouterContact(String cnom, String cemail, String poste) {
        contacts.add(new ContactFournisseur(UUID.randomUUID(), cnom, cemail, poste, contacts.isEmpty()));
    }

    public void desactiver() {
        this.actif = false;
    }

    public record ContactFournisseur(UUID id, String nom, String email, String poste, boolean principal) {
    }
}

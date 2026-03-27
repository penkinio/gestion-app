package com.gestion.catalogue.domain.aggregates;

import com.gestion.catalogue.domain.events.DomainEvent;
import com.gestion.catalogue.domain.events.PrixModifie;
import com.gestion.catalogue.domain.events.ProduitCree;
import com.gestion.catalogue.domain.events.ProduitDesactive;
import com.gestion.catalogue.domain.valueobjects.Prix;
import com.gestion.catalogue.domain.valueobjects.ProduitId;
import com.gestion.catalogue.domain.valueobjects.Reference;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Getter
public class Produit {

    private final ProduitId id;
    private Reference reference;
    private String nom;
    private Prix prix;
    private UUID categorieId;
    private Integer tvaId;
    private String unite;
    private boolean actif;
    private int version;

    private final List<DomainEvent> domainEvents = new ArrayList<>();

    public static Produit creer(String reference, String nom, Prix prix,
                                UUID categorieId, Integer tvaId, String unite) {
        var p = new Produit(
                new ProduitId(UUID.randomUUID()),
                Reference.of(reference), nom, prix, categorieId, tvaId, unite, true, 0
        );
        p.domainEvents.add(new ProduitCree(p.id, p.reference, p.prix, Instant.now()));
        return p;
    }

    public static Produit reconstituer(UUID id, String reference, String nom, Prix prix,
                                       UUID categorieId, Integer tvaId, String unite,
                                       boolean actif, int version) {
        return new Produit(
                new ProduitId(id), Reference.of(reference), nom, prix,
                categorieId, tvaId, unite, actif, version
        );
    }

    private Produit(ProduitId id, Reference reference, String nom, Prix prix,
                    UUID categorieId, Integer tvaId, String unite, boolean actif, int version) {
        this.id = id;
        this.reference = reference;
        this.nom = nom;
        this.prix = prix;
        this.categorieId = categorieId;
        this.tvaId = tvaId;
        this.unite = unite;
        this.actif = actif;
        this.version = version;
    }

    public void changerPrix(Prix nouveauPrix, String motif) {
        if (!this.actif) throw new IllegalStateException("Impossible de modifier le prix d'un produit desactive");
        var ancien = this.prix;
        this.prix = nouveauPrix;
        this.version++;
        domainEvents.add(new PrixModifie(this.id, ancien, nouveauPrix, motif, Instant.now()));
    }

    public void desactiver() {
        if (!this.actif) return;
        this.actif = false;
        this.version++;
        domainEvents.add(new ProduitDesactive(this.id, Instant.now()));
    }

    public List<DomainEvent> getAndClearEvents() {
        var events = Collections.unmodifiableList(new ArrayList<>(domainEvents));
        domainEvents.clear();
        return events;
    }
}

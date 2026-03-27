package com.gestion.inventaire.domain.aggregates;

import com.gestion.inventaire.domain.events.*;
import com.gestion.inventaire.domain.valueobjects.*;
import lombok.Getter;

import java.time.Instant;
import java.util.*;


@Getter
public class Stock {
    private final UUID id;
    private final UUID produitId;
    private final UUID emplacementId;
    private Quantite quantite;
    private Quantite quantiteMin;
    private Quantite quantiteMax;
    private Quantite reservee;
    private final List<DomainEvent> events = new ArrayList<>();

    public static Stock creer(UUID produitId, UUID emplacementId, Quantite min, Quantite max) {
        var s = new Stock(UUID.randomUUID(), produitId, emplacementId,
                Quantite.of(java.math.BigDecimal.ZERO, min.unite()), min, max,
                Quantite.of(java.math.BigDecimal.ZERO, min.unite()));
        return s;
    }

    public static Stock reconstituer(UUID id, UUID produitId, UUID emplacementId,
                                     Quantite qte, Quantite min, Quantite max, Quantite res) {
        return new Stock(id, produitId, emplacementId, qte, min, max, res);
    }

    private Stock(UUID id, UUID pId, UUID eId, Quantite qte, Quantite min, Quantite max, Quantite res) {
        this.id = id;
        this.produitId = pId;
        this.emplacementId = eId;
        this.quantite = qte;
        this.quantiteMin = min;
        this.quantiteMax = max;
        this.reservee = res;
    }

    public void entrer(Quantite q, String refDoc) {
        this.quantite = quantite.ajouter(q);
        events.add(new StockMisAJour(id, produitId, emplacementId, q, "ENTREE", refDoc, Instant.now()));
        verifierNiveaux();
    }

    public void sortir(Quantite q, String refDoc) {
        this.quantite = quantite.soustraire(q);
        events.add(new StockMisAJour(id, produitId, emplacementId, q, "SORTIE", refDoc, Instant.now()));
        verifierNiveaux();
    }

    public void reserver(Quantite q) {
        var dispo = Quantite.of(quantite.valeur().subtract(reservee.valeur()), quantite.unite());
        if (q.valeur().compareTo(dispo.valeur()) > 0) throw new IllegalStateException("Stock disponible insuffisant");
        this.reservee = reservee.ajouter(q);
    }

    public void liberer(Quantite q) {
        this.reservee = reservee.soustraire(q);
    }

    public NiveauStock getNiveauStock() {
        return NiveauStock.calculer(quantite.valeur(), quantiteMin.valeur(),
                quantiteMax != null ? quantiteMax.valeur() : null);
    }

    private void verifierNiveaux() {
        if (getNiveauStock() == NiveauStock.RUPTURE || getNiveauStock() == NiveauStock.ALERTE) {
            events.add(new AlerteRuptureDetectee(produitId, quantite, quantiteMin, Instant.now()));
        }
    }

    public List<DomainEvent> getAndClearEvents() {
        var e = Collections.unmodifiableList(new ArrayList<>(events));
        events.clear();
        return e;
    }
}

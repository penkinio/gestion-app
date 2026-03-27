package com.gestion.ventes.domain.aggregates;

import com.gestion.ventes.domain.events.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Getter
public class CommandeClient {
    public enum Statut {NOUVEAU, EN_COURS, PREPARATION, EXPEDIE, LIVRE, ANNULE, RETOUR}

    private final UUID id;
    private final String numero;
    private final UUID clientId;
    private Statut statut;
    private final String adresseLivraison;
    private final List<LigneCommande> lignes = new ArrayList<>();
    private final List<DomainEvent> events = new ArrayList<>();

    public static CommandeClient creer(String numero, UUID clientId, String adresse) {
        var c = new CommandeClient(UUID.randomUUID(), numero, clientId, Statut.NOUVEAU, adresse);
        return c;
    }

    private CommandeClient(UUID id, String num, UUID cid, Statut s, String adr) {
        this.id = id;
        this.numero = num;
        this.clientId = cid;
        this.statut = s;
        this.adresseLivraison = adr;
    }

    public void ajouterLigne(UUID produitId, String nom, BigDecimal qte, BigDecimal prix, BigDecimal tva, BigDecimal remise) {
        if (statut != Statut.NOUVEAU) throw new IllegalStateException("Commande non modifiable");
        lignes.add(new LigneCommande(UUID.randomUUID(), produitId, nom, qte, prix, tva, remise));
    }

    public void valider() {
        if (lignes.isEmpty()) throw new IllegalStateException("Commande vide");
        this.statut = Statut.EN_COURS;
        events.add(new CommandePassee(id, clientId, numero, calculerTotalHT(), Instant.now()));
    }

    public void expedier() {
        this.statut = Statut.EXPEDIE;
    }

    public void livrer() {
        this.statut = Statut.LIVRE;
    }

    public BigDecimal calculerTotalHT() {
        return lignes.stream().map(LigneCommande::montantHT).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal calculerTotalTTC() {
        return lignes.stream().map(LigneCommande::montantTTC).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<DomainEvent> getAndClearEvents() {
        var e = Collections.unmodifiableList(new ArrayList<>(events));
        events.clear();
        return e;
    }

    @Getter
    public static class LigneCommande {
        private final UUID id, produitId;
        private final String nomProduit;
        private final BigDecimal quantite, prixUnitaireHT, tauxTVA, remisePct;

        LigneCommande(UUID id, UUID pid, String nom, BigDecimal qte, BigDecimal prix, BigDecimal tva, BigDecimal remise) {
            this.id = id;
            this.produitId = pid;
            this.nomProduit = nom;
            this.quantite = qte;
            this.prixUnitaireHT = prix;
            this.tauxTVA = tva;
            this.remisePct = remise;
        }

        public BigDecimal montantHT() {
            var net = prixUnitaireHT.multiply(BigDecimal.ONE.subtract(remisePct.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP)));
            return quantite.multiply(net).setScale(4, RoundingMode.HALF_UP);
        }

        public BigDecimal montantTTC() {
            return montantHT().multiply(BigDecimal.ONE.add(tauxTVA.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP))).setScale(4, RoundingMode.HALF_UP);
        }
    }
}

package com.gestion.approvisionnement.domain.aggregates;

import com.gestion.approvisionnement.domain.events.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;


@Getter
public class CommandeAchat {
    public enum Statut {BROUILLON, ENVOYEE, CONFIRMEE, PARTIELLEMENT_RECUE, RECUE, ANNULEE}

    private final UUID id;
    private final String numero;
    private final UUID fournisseurId;
    private Statut statut;
    private BigDecimal montantHT = BigDecimal.ZERO;
    private BigDecimal montantTTC = BigDecimal.ZERO;
    private final List<LigneCommande> lignes = new ArrayList<>();
    private final List<DomainEvent> events = new ArrayList<>();

    public static CommandeAchat creer(String numero, UUID fournisseurId) {
        return new CommandeAchat(UUID.randomUUID(), numero, fournisseurId, Statut.BROUILLON);
    }

    public static CommandeAchat reconstituer(UUID id, String numero, UUID fournisseurId, String statut) {
        return new CommandeAchat(id, numero, fournisseurId, Statut.valueOf(statut));
    }

    private CommandeAchat(UUID id, String numero, UUID fournisseurId, Statut statut) {
        this.id = id;
        this.numero = numero;
        this.fournisseurId = fournisseurId;
        this.statut = statut;
    }

    public void ajouterLigne(UUID produitId, BigDecimal qte, BigDecimal prix) {
        if (statut != Statut.BROUILLON) throw new IllegalStateException("Commande non modifiable en statut " + statut);
        lignes.add(new LigneCommande(UUID.randomUUID(), produitId, qte, prix));
        recalculerMontants();
    }

    public void envoyer() {
        if (lignes.isEmpty()) throw new IllegalStateException("Commande vide");
        this.statut = Statut.ENVOYEE;
        events.add(new CommandeAchatEnvoyee(id, fournisseurId, montantTTC, Instant.now()));
    }

    public void receptionner(List<ReceptionLigne> receptions) {
        receptions.forEach(r -> lignes.stream()
                .filter(l -> l.produitId().equals(r.produitId()))
                .findFirst().ifPresent(l -> l.receptionner(r.quantiteRecue())));
        var allSoldees = lignes.stream().allMatch(LigneCommande::estSoldee);
        this.statut = allSoldees ? Statut.RECUE : Statut.PARTIELLEMENT_RECUE;
        var produits = receptions.stream()
                .map(r -> new LivraisonRecue.ProduitRecu(r.produitId(), r.emplacementId(), r.quantiteRecue(), r.unite()))
                .toList();
        events.add(new LivraisonRecue(id, fournisseurId, produits, Instant.now()));
    }

    public void annuler() {
        if (statut == Statut.RECUE) throw new IllegalStateException("Impossible d annuler une commande recue");
        this.statut = Statut.ANNULEE;
    }

    private void recalculerMontants() {
        this.montantHT = lignes.stream().map(l -> l.prixUnitaire().multiply(l.quantiteCommandee())).reduce(BigDecimal.ZERO, BigDecimal::add);
        this.montantTTC = montantHT.multiply(new BigDecimal("1.20"));
    }

    public List<DomainEvent> getAndClearEvents() {
        var e = Collections.unmodifiableList(new ArrayList<>(events));
        events.clear();
        return e;
    }

    public record LigneCommande(UUID id, UUID produitId, BigDecimal quantiteCommandee, BigDecimal prixUnitaire) {
        private static BigDecimal quantiteRecue = BigDecimal.ZERO;

        public void receptionner(BigDecimal q) {
            this.quantiteRecue = quantiteRecue.add(q);
        }

        public boolean estSoldee() {
            return quantiteRecue.compareTo(quantiteCommandee) >= 0;
        }
    }

    public record ReceptionLigne(UUID produitId, UUID emplacementId, BigDecimal quantiteRecue, String unite) {
    }
}

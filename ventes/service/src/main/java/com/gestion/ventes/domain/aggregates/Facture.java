package com.gestion.ventes.domain.aggregates;

import com.gestion.ventes.domain.events.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

@Getter
public class Facture {
    public enum Statut {BROUILLON, EMISE, PARTIELLEMENT_PAYEE, PAYEE, EN_RETARD, ANNULEE}

    private final UUID id;
    private final String numero;
    private final UUID clientId;
    private UUID commandeClientId;
    private final LocalDate dateEmission;
    private final LocalDate dateEcheance;
    private final BigDecimal montantHT;
    private final BigDecimal montantTVA;
    private final BigDecimal montantTTC;
    private Statut statut;
    private BigDecimal montantPaye = BigDecimal.ZERO;
    private final List<DomainEvent> events = new ArrayList<>();

    public static Facture emettre(UUID clientId, UUID commandeId, String numero,
                                  BigDecimal ht, BigDecimal tva, BigDecimal ttc, int delaiJours) {
        var f = new Facture(UUID.randomUUID(), numero, clientId, commandeId,
                LocalDate.now(), LocalDate.now().plusDays(delaiJours), ht, tva, ttc, Statut.EMISE);
        f.events.add(new FactureEmise(f.id, clientId, numero, ttc, f.dateEcheance, Instant.now()));
        return f;
    }

    public static Facture reconstituer(UUID id, String numero, UUID clientId, UUID commandeId,
                                       LocalDate emission, LocalDate echeance, BigDecimal ht, BigDecimal tva, BigDecimal ttc,
                                       String statut, BigDecimal paye) {
        var f = new Facture(id, numero, clientId, commandeId, emission, echeance, ht, tva, ttc, Statut.valueOf(statut));
        f.montantPaye = paye;
        return f;
    }

    private Facture(UUID id, String num, UUID cid, UUID cmdId, LocalDate em, LocalDate ec,
                    BigDecimal ht, BigDecimal tva, BigDecimal ttc, Statut s) {
        this.id = id;
        this.numero = num;
        this.clientId = cid;
        this.commandeClientId = cmdId;
        this.dateEmission = em;
        this.dateEcheance = ec;
        this.montantHT = ht;
        this.montantTVA = tva;
        this.montantTTC = ttc;
        this.statut = s;
    }

    public void enregistrerPaiement(BigDecimal montant, String mode) {
        if (statut == Statut.PAYEE || statut == Statut.ANNULEE)
            throw new IllegalStateException("Facture non payable en statut " + statut);
        this.montantPaye = montantPaye.add(montant);
        this.statut = montantPaye.compareTo(montantTTC) >= 0 ? Statut.PAYEE : Statut.PARTIELLEMENT_PAYEE;
        events.add(new PaiementRecu(id, clientId, montant, mode, Instant.now()));
    }

    public BigDecimal montantRestant() {
        return montantTTC.subtract(montantPaye);
    }

    public boolean estEnRetard() {
        return !statut.equals(Statut.PAYEE) && LocalDate.now().isAfter(dateEcheance);
    }

    public List<DomainEvent> getAndClearEvents() {
        var e = Collections.unmodifiableList(new ArrayList<>(events));
        events.clear();
        return e;
    }
}

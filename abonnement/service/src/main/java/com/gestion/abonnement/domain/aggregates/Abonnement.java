package com.gestion.abonnement.domain.aggregates;

import com.gestion.abonnement.domain.events.*;
import com.gestion.abonnement.domain.valueobjects.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;


@Getter
public class Abonnement {
    public enum Statut {TRIAL, ACTIF, SUSPENDU, RESILIE, EXPIRE}

    private final UUID id;
    private final String numero;
    private final UUID clientId;
    private final UUID planId;
    private Statut statut;
    private FrequenceFacturation frequence;
    private PeriodeAbonnement periode;
    private LocalDate prochainRenouvellement;
    private BigDecimal montantPeriodicite;
    private BigDecimal promoPct;
    private boolean renouvellementAuto;
    private int nbEchecsPaiement;
    private static final int MAX_ECHECS = 3;
    private static final BigDecimal CENT = BigDecimal.valueOf(100);
    private final List<DomainEvent> events = new ArrayList<>();

    public static Abonnement souscrire(String numero, UUID clientId, UUID planId,
                                       FrequenceFacturation freq, BigDecimal montant, BigDecimal promo, boolean trial) {
        var a = new Abonnement(UUID.randomUUID(), numero, clientId, planId,
                trial ? Statut.TRIAL : Statut.ACTIF, freq,
                PeriodeAbonnement.of(LocalDate.now(), null),
                freq.prochainRenouvellement(LocalDate.now()),
                montant, promo, true, 0);
        a.events.add(new AbonnementSouscrit(a.id, clientId, planId, freq, Instant.now()));
        return a;
    }

    public static Abonnement reconstituer(UUID id, String num, UUID cid, UUID pid, String statut,
                                          String freq, LocalDate debut, LocalDate fin, LocalDate prochainRen,
                                          BigDecimal montant, BigDecimal promo, boolean auto, int echecs) {
        return new Abonnement(id, num, cid, pid, Statut.valueOf(statut),
                FrequenceFacturation.valueOf(freq),
                PeriodeAbonnement.of(debut, fin), prochainRen,
                montant, promo, auto, echecs);
    }


    private Abonnement(UUID id, String num, UUID cid, UUID pid, Statut s, FrequenceFacturation f,
                       PeriodeAbonnement p, LocalDate prochain, BigDecimal m, BigDecimal prom, boolean auto, int echecs) {
        this.id = id;
        this.numero = num;
        this.clientId = cid;
        this.planId = pid;
        this.statut = s;
        this.frequence = f;
        this.periode = p;
        this.prochainRenouvellement = prochain;
        this.montantPeriodicite = m;
        this.promoPct = prom;
        this.renouvellementAuto = auto;
        this.nbEchecsPaiement = echecs;
    }


    public BigDecimal calculerMontantNet() {
        return montantPeriodicite.multiply(BigDecimal.ONE.subtract(promoPct.divide(CENT, 4, RoundingMode.HALF_UP)));
    }

    /** Calculate MRR directly from entity fields without full domain-object reconstitution. */
    public static BigDecimal calculerMRR(BigDecimal montantPeriodicite, BigDecimal promoPct,
                                         FrequenceFacturation frequence) {
        BigDecimal net = montantPeriodicite.multiply(BigDecimal.ONE.subtract(promoPct.divide(CENT, 4, RoundingMode.HALF_UP)));
        return net.multiply(frequence.facteurMRR()).setScale(2, RoundingMode.HALF_UP);
    }


    public BigDecimal calculerMRR() {
        return calculerMontantNet().multiply(frequence.facteurMRR()).setScale(2, RoundingMode.HALF_UP);
    }


    public void activer() {
        if (statut == Statut.TRIAL) {
            this.statut = Statut.ACTIF;
            this.nbEchecsPaiement = 0;
        }
    }


    public void renouveler() {
        if (statut != Statut.ACTIF) throw new IllegalStateException("Abonnement non renouvelable: " + statut);
        var precedent = prochainRenouvellement;
        this.prochainRenouvellement = frequence.prochainRenouvellement(prochainRenouvellement);
        this.nbEchecsPaiement = 0;
        events.add(new AbonnementRenouvele(id, clientId, calculerMontantNet(), prochainRenouvellement, Instant.now()));
    }


    public void signalerEchecPaiement() {
        this.nbEchecsPaiement++;
        events.add(new PaiementEchoue(id, clientId, nbEchecsPaiement, Instant.now()));

        if (nbEchecsPaiement >= MAX_ECHECS) suspendre();
    }


    public void suspendre() {
        this.statut = Statut.SUSPENDU;
    }


    public void resilier(String motif) {
        if (statut == Statut.RESILIE) return;
        this.statut = Statut.RESILIE;
        events.add(new AbonnementResilie(id, clientId, motif, Instant.now()));
    }


    public List<DomainEvent> getAndClearEvents() {
        var e = Collections.unmodifiableList(new ArrayList<>(events));
        events.clear();
        return e;
    }
}

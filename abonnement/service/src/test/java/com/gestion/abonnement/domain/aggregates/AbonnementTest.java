package com.gestion.abonnement.domain.aggregates;

import com.gestion.abonnement.domain.valueobjects.FrequenceFacturation;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AbonnementTest {

    @Test
    void testSouscrire() {
        UUID clientId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        BigDecimal montant = new BigDecimal("100.00");
        BigDecimal promo = new BigDecimal("10.00");

        Abonnement abonnement = Abonnement.souscrire(
                "AB-2023-001",
                clientId,
                planId,
                FrequenceFacturation.MENSUEL,
                montant,
                promo,
                false
        );

        assertNotNull(abonnement.getId());
        assertEquals("AB-2023-001", abonnement.getNumero());
        assertEquals(clientId, abonnement.getClientId());
        assertEquals(planId, abonnement.getPlanId());
        assertEquals(Abonnement.Statut.ACTIF, abonnement.getStatut());
        assertEquals(FrequenceFacturation.MENSUEL, abonnement.getFrequence());
        assertEquals(montant, abonnement.getMontantPeriodicite());
        assertEquals(promo, abonnement.getPromoPct());
        assertTrue(abonnement.isRenouvellementAuto());
    }

    @Test
    void testCalculerMontantNet() {
        Abonnement abonnement = Abonnement.reconstituer(
                UUID.randomUUID(), "NUM", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "MENSUEL", LocalDate.now(), LocalDate.now().plusMonths(1), LocalDate.now().plusMonths(1),
                new BigDecimal("100.00"), new BigDecimal("20.00"), true, 0
        );

        BigDecimal montantNet = abonnement.calculerMontantNet();
        // 100 * (1 - 20/100) = 80
        assertEquals(0, new BigDecimal("80.00").compareTo(montantNet));
    }

    @Test
    void testResilier() {
        Abonnement abonnement = Abonnement.reconstituer(
                UUID.randomUUID(), "NUM", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "MENSUEL", LocalDate.now(), LocalDate.now().plusMonths(1), LocalDate.now().plusMonths(1),
                new BigDecimal("100.00"), BigDecimal.ZERO, true, 0
        );

        abonnement.resilier("Client requested");
        assertEquals(Abonnement.Statut.RESILIE, abonnement.getStatut());
    }

    @Test
    void testSignalerEchecPaiement() {
        Abonnement abonnement = Abonnement.reconstituer(
                UUID.randomUUID(), "NUM", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "MENSUEL", LocalDate.now(), LocalDate.now().plusMonths(1), LocalDate.now().plusMonths(1),
                new BigDecimal("100.00"), BigDecimal.ZERO, true, 0
        );

        abonnement.signalerEchecPaiement();
        assertEquals(1, abonnement.getNbEchecsPaiement());
        assertEquals(Abonnement.Statut.ACTIF, abonnement.getStatut());

        abonnement.signalerEchecPaiement();
        abonnement.signalerEchecPaiement();
        assertEquals(3, abonnement.getNbEchecsPaiement());
        assertEquals(Abonnement.Statut.SUSPENDU, abonnement.getStatut());
    }

    @Test
    void testCalculerMRR() {
        Abonnement abonnement = Abonnement.reconstituer(
                UUID.randomUUID(), "NUM", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "ANNUEL", LocalDate.now(), LocalDate.now().plusYears(1), LocalDate.now().plusYears(1),
                new BigDecimal("1200.00"), new BigDecimal("10.00"), true, 0
        );

        // Montant Net = 1200 * (1 - 0.1) = 1080
        // MRR = 1080 * (1/12) = 90
        BigDecimal mrr = abonnement.calculerMRR();
        assertTrue(new BigDecimal("90.00").compareTo(mrr) == 0, "Expected 90.00 but got " + mrr);
    }

    @Test
    void testActiver() {
        Abonnement trial = Abonnement.souscrire("NUM", UUID.randomUUID(), UUID.randomUUID(), 
                FrequenceFacturation.MENSUEL, new BigDecimal("10.00"), BigDecimal.ZERO, true);
        
        assertEquals(Abonnement.Statut.TRIAL, trial.getStatut());
        
        trial.activer();
        assertEquals(Abonnement.Statut.ACTIF, trial.getStatut());
    }

    @Test
    void testRenouveler() {
        LocalDate debut = LocalDate.now();
        LocalDate prochain = debut.plusMonths(1);
        Abonnement abonnement = Abonnement.reconstituer(
                UUID.randomUUID(), "NUM", UUID.randomUUID(), UUID.randomUUID(),
                "ACTIF", "MENSUEL", debut, null, prochain,
                new BigDecimal("100.00"), BigDecimal.ZERO, true, 2
        );

        abonnement.renouveler();
        
        assertEquals(prochain.plusMonths(1), abonnement.getProchainRenouvellement());
        assertEquals(0, abonnement.getNbEchecsPaiement());
        assertFalse(abonnement.getAndClearEvents().isEmpty());
    }

    @Test
    void testRenouveler_ErreurSiNonActif() {
        Abonnement suspendu = Abonnement.reconstituer(
                UUID.randomUUID(), "NUM", UUID.randomUUID(), UUID.randomUUID(),
                "SUSPENDU", "MENSUEL", LocalDate.now(), null, LocalDate.now().plusMonths(1),
                new BigDecimal("100.00"), BigDecimal.ZERO, true, 0
        );

        assertThrows(IllegalStateException.class, suspendu::renouveler);
    }
}

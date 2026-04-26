package com.gestion.ventes.domain.aggregates;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FactureTest {

    @Test
    void testEmettreFacture() {
        UUID clientId = UUID.randomUUID();
        UUID commandeId = UUID.randomUUID();
        Facture facture = Facture.emettre(clientId, commandeId, "FAC-001", 
                BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.valueOf(120), 30);

        assertEquals("FAC-001", facture.getNumero());
        assertEquals(clientId, facture.getClientId());
        assertEquals(commandeId, facture.getCommandeClientId());
        assertEquals(Facture.Statut.EMISE, facture.getStatut());
        assertEquals(0, BigDecimal.valueOf(120).compareTo(facture.getMontantTTC()));
        assertEquals(0, BigDecimal.ZERO.compareTo(facture.getMontantPaye()));
        assertFalse(facture.getAndClearEvents().isEmpty());
    }

    @Test
    void testEnregistrerPaiement() {
        Facture facture = Facture.emettre(UUID.randomUUID(), UUID.randomUUID(), "FAC-001",
                BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.valueOf(120), 30);

        facture.enregistrerPaiement(BigDecimal.valueOf(50), "CB");
        assertEquals(Facture.Statut.PARTIELLEMENT_PAYEE, facture.getStatut());
        assertEquals(0, BigDecimal.valueOf(50).compareTo(facture.getMontantPaye()));
        assertEquals(0, BigDecimal.valueOf(70).compareTo(facture.montantRestant()));

        facture.enregistrerPaiement(BigDecimal.valueOf(70), "VIREMENT");
        assertEquals(Facture.Statut.PAYEE, facture.getStatut());
        assertEquals(0, BigDecimal.valueOf(120).compareTo(facture.getMontantPaye()));
        assertEquals(0, BigDecimal.ZERO.compareTo(facture.montantRestant()));
    }

    @Test
    void testPaiementFacturePayee() {
        Facture facture = Facture.emettre(UUID.randomUUID(), UUID.randomUUID(), "FAC-001",
                BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.valueOf(120), 30);
        facture.enregistrerPaiement(BigDecimal.valueOf(120), "CB");

        assertThrows(IllegalStateException.class, () -> facture.enregistrerPaiement(BigDecimal.TEN, "CB"));
    }
}

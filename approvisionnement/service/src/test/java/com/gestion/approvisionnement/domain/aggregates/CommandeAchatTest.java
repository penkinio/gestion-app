package com.gestion.approvisionnement.domain.aggregates;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CommandeAchatTest {

    @Test
    void testCreerCommandeAchat() {
        UUID fournisseurId = UUID.randomUUID();
        String numero = "CA-2026-001";
        
        CommandeAchat commande = CommandeAchat.creer(numero, fournisseurId);
        
        assertNotNull(commande.getId());
        assertEquals(numero, commande.getNumero());
        assertEquals(fournisseurId, commande.getFournisseurId());
        assertEquals(CommandeAchat.Statut.BROUILLON, commande.getStatut());
        assertTrue(commande.getLignes().isEmpty());
    }

    @Test
    void testAjouterLigne() {
        CommandeAchat commande = CommandeAchat.creer("CA-001", UUID.randomUUID());
        UUID produitId = UUID.randomUUID();
        BigDecimal qte = new BigDecimal("10");
        BigDecimal prix = new BigDecimal("100");

        commande.ajouterLigne(produitId, qte, prix);

        assertEquals(1, commande.getLignes().size());
        assertEquals(new BigDecimal("1000.00"), commande.getMontantHT().setScale(2));
        assertEquals(new BigDecimal("1200.00"), commande.getMontantTTC().setScale(2));
    }

    @Test
    void testEnvoyerCommande() {
        CommandeAchat commande = CommandeAchat.creer("CA-001", UUID.randomUUID());
        commande.ajouterLigne(UUID.randomUUID(), BigDecimal.ONE, BigDecimal.TEN);

        commande.envoyer();

        assertEquals(CommandeAchat.Statut.ENVOYEE, commande.getStatut());
        assertEquals(1, commande.getEvents().size());
    }

    @Test
    void testEnvoyerCommandeAVideEchoue() {
        CommandeAchat commande = CommandeAchat.creer("CA-001", UUID.randomUUID());
        
        assertThrows(IllegalStateException.class, commande::envoyer);
    }

    @Test
    void testAnnulerCommande() {
        CommandeAchat commande = CommandeAchat.creer("CA-001", UUID.randomUUID());
        
        commande.annuler();
        
        assertEquals(CommandeAchat.Statut.ANNULEE, commande.getStatut());
    }

    @Test
    void testAnnulerCommandeRecueEchoue() {
        CommandeAchat commande = CommandeAchat.creer("CA-001", UUID.randomUUID());
        UUID produitId = UUID.randomUUID();
        commande.ajouterLigne(produitId, BigDecimal.TEN, BigDecimal.TEN);
        commande.envoyer();
        
        List<CommandeAchat.ReceptionLigne> receptions = List.of(
            new CommandeAchat.ReceptionLigne(produitId, UUID.randomUUID(), BigDecimal.TEN, "U")
        );
        commande.receptionner(receptions);
        
        assertEquals(CommandeAchat.Statut.RECUE, commande.getStatut());
        assertThrows(IllegalStateException.class, commande::annuler);
    }

    @Test
    void testReceptionPartielle() {
        CommandeAchat commande = CommandeAchat.creer("CA-001", UUID.randomUUID());
        UUID produitId = UUID.randomUUID();
        commande.ajouterLigne(produitId, BigDecimal.TEN, BigDecimal.TEN);
        commande.envoyer();

        List<CommandeAchat.ReceptionLigne> receptions = List.of(
                new CommandeAchat.ReceptionLigne(produitId, UUID.randomUUID(), new BigDecimal("5"), "U")
        );
        commande.receptionner(receptions);

        assertEquals(CommandeAchat.Statut.PARTIELLEMENT_RECUE, commande.getStatut());
    }
}

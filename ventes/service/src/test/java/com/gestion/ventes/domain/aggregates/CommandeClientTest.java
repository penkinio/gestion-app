package com.gestion.ventes.domain.aggregates;

import com.gestion.ventes.domain.events.CommandePassee;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CommandeClientTest {

    @Test
    void testCreerCommande() {
        UUID clientId = UUID.randomUUID();
        CommandeClient commande = CommandeClient.creer("CC001", clientId, "123 Rue de la Paix");

        assertEquals("CC001", commande.getNumero());
        assertEquals(clientId, commande.getClientId());
        assertEquals(CommandeClient.Statut.NOUVEAU, commande.getStatut());
        assertEquals("123 Rue de la Paix", commande.getAdresseLivraison());
        assertTrue(commande.getLignes().isEmpty());
    }

    @Test
    void testAjouterLigne() {
        CommandeClient commande = CommandeClient.creer("CC001", UUID.randomUUID(), "Adresse");
        UUID produitId = UUID.randomUUID();
        
        commande.ajouterLigne(produitId, "Produit A", BigDecimal.TEN, BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.ZERO);
        
        assertEquals(1, commande.getLignes().size());
        CommandeClient.LigneCommande ligne = commande.getLignes().get(0);
        assertEquals(produitId, ligne.getProduitId());
        assertEquals("Produit A", ligne.getNomProduit());
        assertEquals(0, BigDecimal.TEN.compareTo(ligne.getQuantite()));
        assertEquals(0, BigDecimal.valueOf(1000).compareTo(ligne.montantHT()));
        assertEquals(0, BigDecimal.valueOf(1200).compareTo(ligne.montantTTC()));
    }

    @Test
    void testCalculerTotaux() {
        CommandeClient commande = CommandeClient.creer("CC001", UUID.randomUUID(), "Adresse");
        
        commande.ajouterLigne(UUID.randomUUID(), "P1", BigDecimal.valueOf(2), BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.ZERO);
        commande.ajouterLigne(UUID.randomUUID(), "P2", BigDecimal.valueOf(1), BigDecimal.valueOf(50), BigDecimal.valueOf(10), BigDecimal.valueOf(10));
        
        // P1: HT = 2 * 100 = 200, TTC = 200 * 1.2 = 240
        // P2: HT = 1 * (50 * 0.9) = 45, TTC = 45 * 1.1 = 49.5
        // Total HT = 245, Total TTC = 289.5
        
        assertEquals(0, BigDecimal.valueOf(245).compareTo(commande.calculerTotalHT()));
        assertEquals(0, BigDecimal.valueOf(289.5).compareTo(commande.calculerTotalTTC()));
    }

    @Test
    void testValiderCommande() {
        CommandeClient commande = CommandeClient.creer("CC001", UUID.randomUUID(), "Adresse");
        commande.ajouterLigne(UUID.randomUUID(), "P1", BigDecimal.ONE, BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.ZERO);
        
        commande.valider();
        
        assertEquals(CommandeClient.Statut.EN_COURS, commande.getStatut());
        assertEquals(1, commande.getAndClearEvents().size());
        assertTrue(commande.getAndClearEvents().isEmpty());
    }

    @Test
    void testValiderCommandeVide() {
        CommandeClient commande = CommandeClient.creer("CC001", UUID.randomUUID(), "Adresse");
        assertThrows(IllegalStateException.class, commande::valider);
    }

    @Test
    void testModifierCommandeValidee() {
        CommandeClient commande = CommandeClient.creer("CC001", UUID.randomUUID(), "Adresse");
        commande.ajouterLigne(UUID.randomUUID(), "P1", BigDecimal.ONE, BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.ZERO);
        commande.valider();
        
        assertThrows(IllegalStateException.class, () -> 
            commande.ajouterLigne(UUID.randomUUID(), "P2", BigDecimal.ONE, BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.ZERO)
        );
    }
}

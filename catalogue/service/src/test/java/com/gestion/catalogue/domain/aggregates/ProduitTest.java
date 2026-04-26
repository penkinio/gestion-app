package com.gestion.catalogue.domain.aggregates;

import com.gestion.catalogue.domain.events.DomainEvent;
import com.gestion.catalogue.domain.events.PrixModifie;
import com.gestion.catalogue.domain.events.ProduitCree;
import com.gestion.catalogue.domain.events.ProduitDesactive;
import com.gestion.catalogue.domain.valueobjects.Prix;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ProduitTest {

    @Test
    void testCreerProduit() {
        Prix prix = Prix.of(new BigDecimal("100.00"), new BigDecimal("20.00"));
        UUID categorieId = UUID.randomUUID();

        Produit produit = Produit.creer(
                "LP-001",
                "Laptop",
                prix,
                categorieId,
                1,
                "UNITE"
        );

        assertNotNull(produit.getId());
        assertEquals("LP-001", produit.getReference().valeur());
        assertEquals("Laptop", produit.getNom());
        assertEquals(prix, produit.getPrix());
        assertTrue(produit.isActif());
        assertEquals(0, produit.getVersion());

        List<DomainEvent> events = produit.getAndClearEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof ProduitCree);
        ProduitCree event = (ProduitCree) events.get(0);
        assertEquals(produit.getId(), event.produitId());
        assertEquals(produit.getReference(), event.reference());
    }

    @Test
    void testChangerPrix() {
        Prix ancienPrix = Prix.of(new BigDecimal("100.00"), new BigDecimal("20.00"));
        Produit produit = Produit.creer("LP-001", "Laptop", ancienPrix, UUID.randomUUID(), 1, "U");
        produit.getAndClearEvents();

        Prix nouveauPrix = Prix.of(new BigDecimal("120.00"), new BigDecimal("20.00"));
        produit.changerPrix(nouveauPrix, "Inflation");

        assertEquals(nouveauPrix, produit.getPrix());
        assertEquals(1, produit.getVersion());

        List<DomainEvent> events = produit.getAndClearEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof PrixModifie);
        PrixModifie event = (PrixModifie) events.get(0);
        assertEquals(ancienPrix, event.ancienPrix());
        assertEquals(nouveauPrix, event.nouveauPrix());
    }

    @Test
    void testChangerPrixProduitDesactive() {
        Produit produit = Produit.creer("LP-001", "Laptop", Prix.of(BigDecimal.ONE, BigDecimal.ZERO), UUID.randomUUID(), 1, "U");
        produit.desactiver();

        Prix nouveauPrix = Prix.of(new BigDecimal("120.00"), new BigDecimal("20.00"));
        assertThrows(IllegalStateException.class, () -> produit.changerPrix(nouveauPrix, "Fail"));
    }

    @Test
    void testDesactiver() {
        Produit produit = Produit.creer("LP-001", "Laptop", Prix.of(BigDecimal.ONE, BigDecimal.ZERO), UUID.randomUUID(), 1, "U");
        produit.getAndClearEvents();
        
        produit.desactiver();

        assertFalse(produit.isActif());
        assertEquals(1, produit.getVersion());

        List<DomainEvent> events = produit.getAndClearEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof ProduitDesactive);
    }
}

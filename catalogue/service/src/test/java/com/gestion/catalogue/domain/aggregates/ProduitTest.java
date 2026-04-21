package com.gestion.catalogue.domain.aggregates;

import com.gestion.catalogue.domain.valueobjects.Prix;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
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
    }

    @Test
    void testChangerPrix() {
        Prix ancienPrix = Prix.of(new BigDecimal("100.00"), new BigDecimal("20.00"));
        Produit produit = Produit.creer("LP-001", "Laptop", ancienPrix, UUID.randomUUID(), 1, "U");

        Prix nouveauPrix = Prix.of(new BigDecimal("120.00"), new BigDecimal("20.00"));
        produit.changerPrix(nouveauPrix, "Inflation");

        assertEquals(nouveauPrix, produit.getPrix());
        assertEquals(1, produit.getVersion());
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
        produit.desactiver();

        assertFalse(produit.isActif());
        assertEquals(1, produit.getVersion());
    }
}

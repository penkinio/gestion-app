package com.gestion.sharedkernel.domain.valueobjects;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ArgentTest {

    @Test
    void testArgentOf() {
        Argent argent = Argent.of(new BigDecimal("100.12345"), "eur");
        assertEquals(new BigDecimal("100.1235"), argent.montant());
        assertEquals("EUR", argent.devise());
    }

    @Test
    void testEur() {
        Argent argent = Argent.eur(new BigDecimal("50"));
        assertEquals("EUR", argent.devise());
        assertEquals(0, new BigDecimal("50.0000").compareTo(argent.montant()));
    }

    @Test
    void testAjouter() {
        Argent a1 = Argent.eur(new BigDecimal("100"));
        Argent a2 = Argent.eur(new BigDecimal("50"));
        Argent result = a1.ajouter(a2);
        assertEquals(0, new BigDecimal("150.0000").compareTo(result.montant()));
    }

    @Test
    void testAjouterDeviseIncompatible() {
        Argent a1 = Argent.eur(new BigDecimal("100"));
        Argent a2 = Argent.of(new BigDecimal("50"), "USD");
        assertThrows(IllegalArgumentException.class, () -> a1.ajouter(a2));
    }

    @Test
    void testMultiplier() {
        Argent argent = Argent.eur(new BigDecimal("100"));
        Argent result = argent.multiplier(new BigDecimal("1.2"));
        assertEquals(0, new BigDecimal("120.0000").compareTo(result.montant()));
    }

    @Test
    void testEstPositif() {
        assertTrue(Argent.eur(new BigDecimal("0.01")).estPositif());
        assertFalse(Argent.eur(BigDecimal.ZERO).estPositif());
        assertFalse(Argent.eur(new BigDecimal("-1")).estPositif());
    }
}

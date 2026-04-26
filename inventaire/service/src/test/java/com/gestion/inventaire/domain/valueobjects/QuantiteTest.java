package com.gestion.inventaire.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class QuantiteTest {

    @Test
    void testCreationValide() {
        Quantite q = Quantite.of(new BigDecimal("10.000"), "KG");
        assertEquals(new BigDecimal("10.000"), q.valeur());
        assertEquals("KG", q.unite());
    }

    @Test
    void testCreationNegativeInvalide() {
        assertThrows(IllegalArgumentException.class, () -> Quantite.of(new BigDecimal("-1"), "U"));
    }

    @Test
    void testAjouter() {
        Quantite q1 = Quantite.of(new BigDecimal("10.500"), "U");
        Quantite q2 = Quantite.of(new BigDecimal("5.500"), "U");
        Quantite result = q1.ajouter(q2);
        assertEquals(new BigDecimal("16.000"), result.valeur());
    }

    @Test
    void testAjouterUniteDifferente() {
        Quantite q1 = Quantite.of(new BigDecimal("10"), "KG");
        Quantite q2 = Quantite.of(new BigDecimal("5"), "U");
        assertThrows(IllegalArgumentException.class, () -> q1.ajouter(q2));
    }

    @Test
    void testSoustraire() {
        Quantite q1 = Quantite.of(new BigDecimal("10.000"), "U");
        Quantite q2 = Quantite.of(new BigDecimal("3.000"), "U");
        Quantite result = q1.soustraire(q2);
        assertEquals(new BigDecimal("7.000"), result.valeur());
    }

    @Test
    void testSoustraireTrop() {
        Quantite q1 = Quantite.of(new BigDecimal("10.000"), "U");
        Quantite q2 = Quantite.of(new BigDecimal("15.000"), "U");
        assertThrows(IllegalArgumentException.class, () -> q1.soustraire(q2));
    }
}

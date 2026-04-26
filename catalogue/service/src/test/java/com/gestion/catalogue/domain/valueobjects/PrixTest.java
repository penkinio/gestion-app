package com.gestion.catalogue.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.math.RoundingMode;
import static org.junit.jupiter.api.Assertions.*;

class PrixTest {

    @Test
    void testCreerPrixValide() {
        BigDecimal ht = new BigDecimal("100.00");
        BigDecimal tva = new BigDecimal("20.00");
        Prix prix = Prix.of(ht, tva);

        assertEquals(ht.setScale(4, RoundingMode.HALF_UP), prix.prixHT());
        assertEquals(tva.setScale(2, RoundingMode.HALF_UP), prix.tauxTVA());
    }

    @Test
    void testCreerPrixNegatif() {
        assertThrows(IllegalArgumentException.class, () -> Prix.of(new BigDecimal("-10.00"), new BigDecimal("20.00")));
    }

    @Test
    void testCalculerTTC() {
        Prix prix = Prix.of(new BigDecimal("100.00"), new BigDecimal("20.00"));
        // 100 * (1 + 20/100) = 120
        assertEquals(new BigDecimal("120.0000"), prix.calculerTTC());

        Prix prix2 = Prix.of(new BigDecimal("100.00"), new BigDecimal("5.50"));
        // 100 * (1 + 5.5/100) = 105.5
        assertEquals(new BigDecimal("105.5000"), prix2.calculerTTC());
    }

    @Test
    void testAppliquerRemise() {
        Prix prix = Prix.of(new BigDecimal("100.00"), new BigDecimal("20.00"));
        Prix remise = prix.appliquerRemise(new BigDecimal("10.00"));
        
        // 100 * (1 - 10/100) = 90
        assertEquals(new BigDecimal("90.0000"), remise.prixHT());
        assertEquals(new BigDecimal("20.00"), remise.tauxTVA());
    }
}

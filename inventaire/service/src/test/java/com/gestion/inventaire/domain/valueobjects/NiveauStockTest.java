package com.gestion.inventaire.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class NiveauStockTest {

    @Test
    void testCalculerRupture() {
        assertEquals(NiveauStock.RUPTURE, NiveauStock.calculer(BigDecimal.ZERO, BigDecimal.TEN, null));
    }

    @Test
    void testCalculerAlerte() {
        assertEquals(NiveauStock.ALERTE, NiveauStock.calculer(BigDecimal.valueOf(5), BigDecimal.TEN, null));
        assertEquals(NiveauStock.ALERTE, NiveauStock.calculer(BigDecimal.TEN, BigDecimal.TEN, null));
    }

    @Test
    void testCalculerOk() {
        assertEquals(NiveauStock.OK, NiveauStock.calculer(BigDecimal.valueOf(15), BigDecimal.TEN, BigDecimal.valueOf(100)));
    }

    @Test
    void testCalculerSurstock() {
        assertEquals(NiveauStock.SURSTOCK, NiveauStock.calculer(BigDecimal.valueOf(110), BigDecimal.TEN, BigDecimal.valueOf(100)));
    }
}

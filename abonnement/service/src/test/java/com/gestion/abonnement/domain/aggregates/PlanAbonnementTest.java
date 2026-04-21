package com.gestion.abonnement.domain.aggregates;

import com.gestion.abonnement.domain.valueobjects.FrequenceFacturation;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class PlanAbonnementTest {

    @Test
    void testCreer() {
        PlanAbonnement plan = PlanAbonnement.creer("PREMIUM", "Premium Plan", new BigDecimal("20.00"), new BigDecimal("200.00"));
        
        assertNotNull(plan.getId());
        assertEquals("PREMIUM", plan.getCode());
        assertEquals("Premium Plan", plan.getNom());
        assertEquals(new BigDecimal("20.00"), plan.getPrixMensuel());
        assertEquals(new BigDecimal("200.00"), plan.getPrixAnnuel());
        assertTrue(plan.isActif());
    }

    @Test
    void testCalculerPrix() {
        PlanAbonnement plan = PlanAbonnement.creer("PREMIUM", "Premium Plan", new BigDecimal("20.00"), new BigDecimal("200.00"));
        
        assertEquals(new BigDecimal("20.00"), plan.calculerPrix(FrequenceFacturation.MENSUEL));
        assertEquals(new BigDecimal("200.00"), plan.calculerPrix(FrequenceFacturation.ANNUEL));
        // BIENNAL = Mensuel * 22 = 20 * 22 = 440
        assertEquals(new BigDecimal("440.00"), plan.calculerPrix(FrequenceFacturation.BIENNAL));
    }

    @Test
    void testCalculerPrix_AnnuelParDefaut() {
        PlanAbonnement plan = PlanAbonnement.creer("PREMIUM", "Premium Plan", new BigDecimal("20.00"), null);
        
        // ANNUEL = Mensuel * 12 = 20 * 12 = 240
        assertEquals(new BigDecimal("240.00"), plan.calculerPrix(FrequenceFacturation.ANNUEL));
    }

    @Test
    void testDesactiver() {
        PlanAbonnement plan = PlanAbonnement.creer("PREMIUM", "Premium Plan", new BigDecimal("20.00"), null);
        assertTrue(plan.isActif());
        
        plan.desactiver();
        assertFalse(plan.isActif());
    }
}

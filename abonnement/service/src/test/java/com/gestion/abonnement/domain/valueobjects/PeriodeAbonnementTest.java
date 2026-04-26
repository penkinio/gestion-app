package com.gestion.abonnement.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class PeriodeAbonnementTest {

    @Test
    void testCreation_Succes() {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusMonths(1);
        PeriodeAbonnement periode = PeriodeAbonnement.of(debut, fin);
        
        assertEquals(debut, periode.debut());
        assertEquals(fin, periode.fin());
    }

    @Test
    void testCreation_FinNulle() {
        LocalDate debut = LocalDate.now();
        PeriodeAbonnement periode = PeriodeAbonnement.of(debut, null);
        
        assertEquals(debut, periode.debut());
        assertNull(periode.fin());
    }

    @Test
    void testCreation_ErreurSiDebutApresFin() {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.minusDays(1);
        
        assertThrows(IllegalArgumentException.class, () -> PeriodeAbonnement.of(debut, fin));
    }

    @Test
    void testEstActive() {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusMonths(1);
        PeriodeAbonnement periode = PeriodeAbonnement.of(debut, fin);
        
        assertTrue(periode.estActive(debut));
        assertTrue(periode.estActive(fin));
        assertTrue(periode.estActive(debut.plusDays(15)));
        assertFalse(periode.estActive(debut.minusDays(1)));
        assertFalse(periode.estActive(fin.plusDays(1)));
    }

    @Test
    void testJoursRestants() {
        LocalDate debut = LocalDate.now();
        LocalDate fin = debut.plusDays(10);
        PeriodeAbonnement periode = PeriodeAbonnement.of(debut, fin);
        
        assertEquals(10, periode.joursRestants(debut));
        assertEquals(5, periode.joursRestants(debut.plusDays(5)));
        assertEquals(0, periode.joursRestants(fin));
        assertEquals(Long.MAX_VALUE, PeriodeAbonnement.of(debut, null).joursRestants(debut));
    }
}

package com.gestion.abonnement.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class FrequenceFacturationTest {

    @Test
    void testProchainRenouvellement() {
        LocalDate base = LocalDate.of(2023, 1, 1);
        
        assertEquals(LocalDate.of(2023, 2, 1), FrequenceFacturation.MENSUEL.prochainRenouvellement(base));
        assertEquals(LocalDate.of(2024, 1, 1), FrequenceFacturation.ANNUEL.prochainRenouvellement(base));
        assertEquals(LocalDate.of(2025, 1, 1), FrequenceFacturation.BIENNAL.prochainRenouvellement(base));
    }

    @Test
    void testFacteurMRR() {
        // MENSUEL = 1/1 = 1
        assertEquals(0, BigDecimal.ONE.compareTo(FrequenceFacturation.MENSUEL.facteurMRR()));
        // ANNUEL = 1/12 = 0.0833333333
        assertTrue(new BigDecimal("0.0833333333").compareTo(FrequenceFacturation.ANNUEL.facteurMRR()) == 0);
        // BIENNAL = 1/24 = 0.0416666667
        assertTrue(new BigDecimal("0.0416666667").compareTo(FrequenceFacturation.BIENNAL.facteurMRR()) == 0);
    }
}

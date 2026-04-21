package com.gestion.abonnement.domain.services;

import com.gestion.abonnement.infrastructure.persistence.entity.AbonnementEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.AbonnementMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MRRCalculationServiceTest {

    @Mock
    private AbonnementMapper mapper;

    @InjectMocks
    private MRRCalculationService service;

    @Test
    void testCalculerMRRGlobal() {
        // GIVEN
        AbonnementEntity a1 = new AbonnementEntity();
        a1.setId(UUID.randomUUID());
        a1.setStatut("ACTIF");
        a1.setFrequence("MENSUEL");
        a1.setMontantPeriodicite(new BigDecimal("100.00"));
        a1.setPromoPct(BigDecimal.ZERO);
        a1.setDateDebut(LocalDate.now());

        AbonnementEntity a2 = new AbonnementEntity();
        a2.setId(UUID.randomUUID());
        a2.setStatut("ACTIF");
        a2.setFrequence("ANNUEL");
        a2.setMontantPeriodicite(new BigDecimal("1200.00"));
        a2.setPromoPct(new BigDecimal("10.00")); // Net = 1080 -> MRR = 90
        a2.setDateDebut(LocalDate.now());

        when(mapper.findByStatut("ACTIF")).thenReturn(List.of(a1, a2));

        // WHEN
        BigDecimal totalMRR = service.calculerMRRGlobal();

        // THEN
        // 100 + 90 = 190
        assertTrue(new BigDecimal("190.00").compareTo(totalMRR) == 0, "Expected 190.00 but got " + totalMRR);
    }

    @Test
    void testCalculerMRRGlobal_Vide() {
        when(mapper.findByStatut("ACTIF")).thenReturn(List.of());
        BigDecimal totalMRR = service.calculerMRRGlobal();
        assertEquals(0, BigDecimal.ZERO.compareTo(totalMRR));
    }
}

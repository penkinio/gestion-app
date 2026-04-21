package com.gestion.abonnement.domain.services;

import com.gestion.abonnement.domain.aggregates.Abonnement;
import com.gestion.abonnement.domain.valueobjects.FrequenceFacturation;
import com.gestion.abonnement.infrastructure.persistence.mapper.AbonnementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;


@Service
@RequiredArgsConstructor
public class MRRCalculationService {
    private final AbonnementMapper mapper;

    public BigDecimal calculerMRRGlobal() {
        return mapper.findByStatut("ACTIF").stream()
                .map(e -> Abonnement.calculerMRR(
                        e.getMontantPeriodicite(),
                        e.getPromoPct(),
                        FrequenceFacturation.valueOf(e.getFrequence())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

package com.gestion.abonnement.domain.services;
import com.gestion.abonnement.domain.aggregates.Abonnement;
import com.gestion.abonnement.infrastructure.persistence.entity.AbonnementEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.AbonnementMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
@Service @RequiredArgsConstructor
public class MRRCalculationService {
    private final AbonnementMapper mapper;
    public BigDecimal calculerMRRGlobal() {
        return mapper.findByStatut("ACTIF").stream()
            .map(e -> Abonnement.reconstituer(e.getId(), e.getNumero(), e.getClientId(), e.getPlanId(),
                    e.getStatut(), e.getFrequence(), e.getDateDebut(), e.getDateFin(),
                    e.getProchaineFacturation(), e.getMontantPeriodicite(), e.getPromoPct(),
                    e.isRenouvellementAuto(), e.getNbEchecsPaiement()))
            .map(Abonnement::calculerMRR)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

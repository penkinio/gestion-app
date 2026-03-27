package com.gestion.abonnement.domain.services;

import com.gestion.abonnement.domain.aggregates.Abonnement;
import com.gestion.abonnement.infrastructure.messaging.producer.AbonnementEventProducer;
import com.gestion.abonnement.infrastructure.persistence.entity.*;
import com.gestion.abonnement.infrastructure.persistence.mapper.AbonnementMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class DunningService {
    private final AbonnementMapper mapper;
    private final AbonnementEventProducer eventProducer;

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void traiterRenouvellements() {
        var dus = mapper.findDusAuRenouvellement(LocalDate.now());
        log.info("Dunning: {} abonnements a renouveler", dus.size());
        dus.forEach(entity -> {
            try {
                var abn = toAggregate(entity);
                abn.renouveler();
                entity.setProchaineFacturation(abn.getProchainRenouvellement());
                entity.setNbEchecsPaiement(0);
                mapper.update(entity);
                var paiement = new PaiementAbonnementEntity();
                paiement.setId(UUID.randomUUID());
                paiement.setAbonnementId(entity.getId());
                paiement.setDatePaiement(LocalDate.now());
                paiement.setDatePeriodeDebut(LocalDate.now());
                paiement.setDatePeriodeFin(abn.getProchainRenouvellement());
                paiement.setMontant(abn.calculerMontantNet());
                paiement.setStatut("EN_ATTENTE");
                paiement.setModePaiement("PRELEVEMENT");
                paiement.setTentativeNum(1);
                mapper.insertPaiement(paiement);
                abn.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
            } catch (Exception e) {
                log.error("Erreur renouvellement {}", entity.getId(), e);
            }
        });
    }

    @Transactional
    public void signalerEchec(UUID abonnementId) {
        var entity = mapper.findById(abonnementId).orElseThrow();
        var abn = toAggregate(entity);
        abn.signalerEchecPaiement();
        entity.setStatut(abn.getStatut().name());
        entity.setNbEchecsPaiement(abn.getNbEchecsPaiement());
        mapper.update(entity);
        abn.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
    }

    private Abonnement toAggregate(AbonnementEntity e) {
        return Abonnement.reconstituer(e.getId(), e.getNumero(), e.getClientId(), e.getPlanId(),
                e.getStatut(), e.getFrequence(), e.getDateDebut(), e.getDateFin(),
                e.getProchaineFacturation(), e.getMontantPeriodicite(), e.getPromoPct(),
                e.isRenouvellementAuto(), e.getNbEchecsPaiement());
    }
}

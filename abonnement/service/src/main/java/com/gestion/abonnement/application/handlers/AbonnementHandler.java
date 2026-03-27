package com.gestion.abonnement.application.handlers;

import com.gestion.abonnement.application.commands.SouscrireCommand;
import com.gestion.abonnement.domain.aggregates.Abonnement;
import com.gestion.abonnement.domain.valueobjects.FrequenceFacturation;
import com.gestion.abonnement.infrastructure.messaging.producer.AbonnementEventProducer;
import com.gestion.abonnement.infrastructure.persistence.entity.AbonnementEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;


@Service
@RequiredArgsConstructor
@Slf4j
public class AbonnementHandler {
    private final AbonnementMapper abonnementMapper;
    private final PlanAbonnementMapper planMapper;
    private final AbonnementEventProducer eventProducer;

    @Transactional
    public String souscrire(SouscrireCommand cmd) {
        var plan = planMapper.findById(cmd.planId()).orElseThrow(() -> new IllegalArgumentException("Plan introuvable"));
        var freq = FrequenceFacturation.valueOf(cmd.frequence().toUpperCase());
        var montant = BigDecimal.valueOf(
                freq == FrequenceFacturation.MENSUEL ? plan.getPrixMensuel().doubleValue()
                        : freq == FrequenceFacturation.ANNUEL && plan.getPrixAnnuel() != null ? plan.getPrixAnnuel().doubleValue()
                          : plan.getPrixMensuel().multiply(BigDecimal.valueOf(12)).doubleValue()
        );
        var count = new AtomicInteger(abonnementMapper.findByStatut("ACTIF").size() + 1);
        var numero = "ABN-" + java.time.Year.now() + "-" + String.format("%04d", count.get());
        var abn = Abonnement.souscrire(numero, cmd.clientId(), cmd.planId(), freq, montant, cmd.promoPct(), cmd.trial());

        var entity = new AbonnementEntity();
        entity.setId(abn.getId());
        entity.setNumero(abn.getNumero());
        entity.setClientId(abn.getClientId());
        entity.setPlanId(abn.getPlanId());
        entity.setStatut(abn.getStatut().name());
        entity.setFrequence(abn.getFrequence().name());
        entity.setDateDebut(abn.getPeriode().debut());
        entity.setProchaineFacturation(abn.getProchainRenouvellement());
        entity.setMontantPeriodicite(abn.getMontantPeriodicite());
        entity.setPromoPct(abn.getPromoPct());
        entity.setRenouvellementAuto(abn.isRenouvellementAuto());
        entity.setNbEchecsPaiement(0);
        abonnementMapper.insert(entity);

        abn.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
        log.info("Abonnement souscrit: {}", numero);
        return abn.getId().toString();
    }

    @Transactional
    public void resilier(java.util.UUID id, String motif) {
        var entity = abonnementMapper.findById(id).orElseThrow();
        var abn = Abonnement.reconstituer(entity.getId(), entity.getNumero(), entity.getClientId(),
                entity.getPlanId(), entity.getStatut(), entity.getFrequence(), entity.getDateDebut(),
                entity.getDateFin(), entity.getProchaineFacturation(), entity.getMontantPeriodicite(),
                entity.getPromoPct(), entity.isRenouvellementAuto(), entity.getNbEchecsPaiement());
        abn.resilier(motif);
        entity.setStatut(abn.getStatut().name());
        abonnementMapper.update(entity);
        abn.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
    }
}

package com.gestion.ventes.application.handlers;

import com.gestion.ventes.domain.aggregates.Facture;
import com.gestion.ventes.infrastructure.messaging.producer.VentesEventProducer;
import com.gestion.ventes.infrastructure.persistence.entity.*;
import com.gestion.ventes.infrastructure.persistence.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FactureHandler {
    private final FactureMapper factureMapper;
    private final CommandeClientMapper commandeMapper;
    private final VentesEventProducer eventProducer;

    @Transactional
    public String emettre(UUID commandeId, UUID clientId, BigDecimal ht, BigDecimal tva, BigDecimal ttc) {
        var numero = "FA-" + java.time.Year.now() + "-" + String.format("%04d", factureMapper.findByStatut("EMISE").size() + 1);
        var facture = Facture.emettre(clientId, commandeId, numero, ht, tva, ttc, 30);

        var entity = new FactureEntity();
        entity.setId(facture.getId());
        entity.setNumero(facture.getNumero());
        entity.setCommandeClientId(facture.getCommandeClientId());
        entity.setClientId(facture.getClientId());
        entity.setDateEmission(facture.getDateEmission());
        entity.setDateEcheance(facture.getDateEcheance());
        entity.setMontantHt(facture.getMontantHT());
        entity.setMontantTva(facture.getMontantTVA());
        entity.setMontantTtc(facture.getMontantTTC());
        entity.setStatut(facture.getStatut().name());
        factureMapper.insert(entity);

        facture.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
        return facture.getId().toString();
    }

    @Transactional
    public void enregistrerPaiement(UUID factureId, BigDecimal montant, String mode, String ref) {
        var entity = factureMapper.findById(factureId).orElseThrow(() -> new IllegalArgumentException("Facture introuvable"));
        var paiements = factureMapper.findPaiements(factureId);
        var totalPaye = paiements.stream().map(PaiementEntity::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
        var facture = Facture.reconstituer(entity.getId(), entity.getNumero(), entity.getClientId(),
                entity.getCommandeClientId(), entity.getDateEmission(), entity.getDateEcheance(),
                entity.getMontantHt(), entity.getMontantTva(), entity.getMontantTtc(), entity.getStatut(), totalPaye);
        facture.enregistrerPaiement(montant, mode);

        entity.setStatut(facture.getStatut().name());
        factureMapper.updateStatut(entity);

        var paiementEntity = new PaiementEntity();
        paiementEntity.setId(UUID.randomUUID());
        paiementEntity.setFactureId(factureId);
        paiementEntity.setDatePaiement(LocalDate.now());
        paiementEntity.setMontant(montant);
        paiementEntity.setModePaiement(mode);
        paiementEntity.setReference(ref);
        factureMapper.insertPaiement(paiementEntity);

        facture.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
    }
}

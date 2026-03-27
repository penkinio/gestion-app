package com.gestion.approvisionnement.application.handlers;

import com.gestion.approvisionnement.application.commands.CreerCommandeAchatCommand;
import com.gestion.approvisionnement.domain.aggregates.CommandeAchat;
import com.gestion.approvisionnement.infrastructure.messaging.producer.ApproEventProducer;
import com.gestion.approvisionnement.infrastructure.persistence.entity.*;
import com.gestion.approvisionnement.infrastructure.persistence.mapper.CommandeAchatMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;


@Service
@RequiredArgsConstructor
@Slf4j
public class CommandeAchatHandler {
    private final CommandeAchatMapper mapper;
    private final ApproEventProducer eventProducer;

    @Transactional
    public String creer(CreerCommandeAchatCommand cmd) {
        var counter = new AtomicInteger(mapper.findByStatut("BROUILLON").size() + 1);
        var numero = "CA-" + java.time.Year.now() + "-" + String.format("%03d", counter.get());
        var commande = CommandeAchat.creer(numero, cmd.fournisseurId());
        cmd.lignes().forEach(l -> commande.ajouterLigne(l.produitId(), l.quantite(), l.prixUnitaireHt()));
        var entity = toEntity(commande);
        mapper.insert(entity);
        cmd.lignes().forEach(l -> {
            var ligne = new LigneCommandeAchatEntity();
            ligne.setId(UUID.randomUUID());
            ligne.setCommandeAchatId(commande.getId());
            ligne.setProduitId(l.produitId());
            ligne.setQuantiteCommandee(l.quantite());
            ligne.setPrixUnitaireHt(l.prixUnitaireHt());
            ligne.setQuantiteRecue(java.math.BigDecimal.ZERO);
            ligne.setStatutLigne("EN_ATTENTE");
            mapper.insertLigne(ligne);
        });
        log.info("Commande achat creee: {}", numero);
        return commande.getId().toString();
    }

    @Transactional
    public void envoyer(UUID commandeId) {
        var entity = mapper.findById(commandeId).orElseThrow(() -> new IllegalArgumentException("Commande introuvable"));
        var commande = CommandeAchat.reconstituer(entity.getId(), entity.getNumero(), entity.getFournisseurId(), entity.getStatut());
        commande.envoyer();
        entity.setStatut(commande.getStatut().name());
        mapper.update(entity);
        commande.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
    }

    private CommandeAchatEntity toEntity(CommandeAchat c) {
        var e = new CommandeAchatEntity();
        e.setId(c.getId());
        e.setNumero(c.getNumero());
        e.setFournisseurId(c.getFournisseurId());
        e.setStatut(c.getStatut().name());
        e.setMontantHt(c.getMontantHT());
        e.setMontantTtc(c.getMontantTTC());
        return e;
    }
}

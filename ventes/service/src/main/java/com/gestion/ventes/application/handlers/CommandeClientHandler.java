package com.gestion.ventes.application.handlers;

import com.gestion.ventes.application.commands.PasserCommandeCommand;
import com.gestion.ventes.domain.aggregates.CommandeClient;
import com.gestion.ventes.infrastructure.messaging.producer.VentesEventProducer;
import com.gestion.ventes.infrastructure.persistence.entity.*;
import com.gestion.ventes.infrastructure.persistence.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@RequiredArgsConstructor
@Slf4j
public class CommandeClientHandler {
    private final CommandeClientMapper commandeMapper;
    private final VentesEventProducer eventProducer;

    @Transactional
    public String passer(PasserCommandeCommand cmd) {
        var count = new AtomicInteger(commandeMapper.findByStatut("NOUVEAU").size() + commandeMapper.findByStatut("EN_COURS").size() + 1);
        var numero = "CC-" + java.time.Year.now() + "-" + String.format("%04d", count.get());
        var commande = CommandeClient.creer(numero, cmd.clientId(), cmd.adresseLivraison());
        cmd.lignes().forEach(l -> commande.ajouterLigne(l.produitId(), l.nomProduit(), l.quantite(), l.prixUnitaireHT(), l.tauxTVA(), l.remisePct()));
        commande.valider();

        var entity = new CommandeClientEntity();
        entity.setId(commande.getId());
        entity.setNumero(commande.getNumero());
        entity.setClientId(commande.getClientId());
        entity.setStatut(commande.getStatut().name());
        entity.setAdresseLivraison(commande.getAdresseLivraison());
        commandeMapper.insert(entity);

        commande.getLignes().forEach(l -> {
            var ligne = new LigneCommandeEntity();
            ligne.setId(UUID.randomUUID());
            ligne.setCommandeClientId(commande.getId());
            ligne.setProduitId(l.getProduitId());
            ligne.setNomProduit(l.getNomProduit());
            ligne.setQuantite(l.getQuantite());
            ligne.setPrixUnitaireHt(l.getPrixUnitaireHT());
            ligne.setTauxTva(l.getTauxTVA());
            ligne.setRemisePct(l.getRemisePct());
            commandeMapper.insertLigne(ligne);
        });

        commande.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
        log.info("Commande passee: {}", numero);
        return commande.getId().toString();
    }
}

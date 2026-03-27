package com.gestion.catalogue.application.handlers;

import com.gestion.catalogue.application.commands.CreerProduitCommand;
import com.gestion.catalogue.domain.aggregates.Produit;
import com.gestion.catalogue.domain.repositories.ProduitRepository;
import com.gestion.catalogue.domain.valueobjects.Prix;
import com.gestion.catalogue.domain.valueobjects.Reference;
import com.gestion.catalogue.infrastructure.messaging.producer.CatalogueEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class CreerProduitHandler {

    private final ProduitRepository produitRepository;
    private final CatalogueEventProducer eventProducer;

    @Transactional
    public String handle(CreerProduitCommand cmd) {
        var reference = Reference.of(cmd.reference());
        if (produitRepository.existeParReference(reference)) {
            throw new IllegalArgumentException("La reference existe deja: " + cmd.reference());
        }

        // Recuperation du taux TVA (simplifie, en prod via shared-kernel client)
        var tauxTVA = BigDecimal.valueOf(20.00);

        var prix = Prix.of(cmd.prixVenteHT(), tauxTVA);
        var produit = Produit.creer(
                cmd.reference(), cmd.nom(), prix,
                cmd.categorieId(), cmd.tvaId(), cmd.unite()
        );

        var saved = produitRepository.sauvegarder(produit);
        var events = saved.getAndClearEvents();

        // Publication via Transactional Outbox
        events.forEach(eventProducer::publierDansOutbox);

        log.info("Produit cree: {} - {}", saved.getReference(), saved.getId());
        return saved.getId().toString();
    }
}

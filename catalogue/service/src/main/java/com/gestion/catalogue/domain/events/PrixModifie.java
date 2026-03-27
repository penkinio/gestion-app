package com.gestion.catalogue.domain.events;

import com.gestion.catalogue.domain.valueobjects.*;

import java.time.Instant;

public record PrixModifie(ProduitId produitId, Prix ancienPrix, Prix nouveauPrix, String motif,
                          Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "catalogue.produit.prix_modifie.v1";
    }
}

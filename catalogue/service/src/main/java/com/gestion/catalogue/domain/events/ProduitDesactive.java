package com.gestion.catalogue.domain.events;

import com.gestion.catalogue.domain.valueobjects.ProduitId;

import java.time.Instant;

public record ProduitDesactive(ProduitId produitId, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "catalogue.produit.desactive.v1";
    }
}

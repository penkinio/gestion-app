package com.gestion.catalogue.domain.events;

import com.gestion.catalogue.domain.valueobjects.*;

import java.time.Instant;

public record ProduitCree(ProduitId produitId, Reference reference, Prix prix,
                          Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "catalogue.produit.cree.v1";
    }
}

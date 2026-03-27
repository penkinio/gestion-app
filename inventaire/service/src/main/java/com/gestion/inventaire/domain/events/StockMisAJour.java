package com.gestion.inventaire.domain.events;

import com.gestion.inventaire.domain.valueobjects.Quantite;

import java.time.Instant;
import java.util.UUID;

public record StockMisAJour(UUID stockId, UUID produitId, UUID emplacementId,
                            Quantite quantite, String typeMouvement, String referenceDoc,
                            Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "inventaire.stock.mis_a_jour.v1";
    }
}

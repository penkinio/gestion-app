package com.gestion.ventes.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record CommandePassee(UUID commandeId, UUID clientId, String numero,
                             BigDecimal totalHT, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "ventes.commande.passee.v1";
    }
}

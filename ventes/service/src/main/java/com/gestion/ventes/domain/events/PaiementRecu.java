package com.gestion.ventes.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaiementRecu(UUID factureId, UUID clientId, BigDecimal montant,
                           String modePaiement, Instant occurredAt) implements DomainEvent {

    @Override
    public String eventType() {
        return "ventes.paiement.recu.v1";
    }
}

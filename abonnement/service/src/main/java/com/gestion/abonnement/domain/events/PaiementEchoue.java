package com.gestion.abonnement.domain.events;

import java.time.Instant;
import java.util.UUID;

public record PaiementEchoue(UUID abonnementId, UUID clientId, int tentativeNum,
                             Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "abonnement.paiement.echoue.v1";
    }
}

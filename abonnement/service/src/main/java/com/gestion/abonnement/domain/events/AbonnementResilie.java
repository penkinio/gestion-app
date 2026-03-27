package com.gestion.abonnement.domain.events;

import java.time.Instant;
import java.util.UUID;


public record AbonnementResilie(UUID abonnementId, UUID clientId, String motif,
                                Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "abonnement.abonnement.resilie.v1";
    }
}

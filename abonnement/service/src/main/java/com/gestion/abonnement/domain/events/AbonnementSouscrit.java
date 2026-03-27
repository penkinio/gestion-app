package com.gestion.abonnement.domain.events;

import com.gestion.abonnement.domain.valueobjects.FrequenceFacturation;

import java.time.Instant;
import java.util.UUID;

public record AbonnementSouscrit(UUID abonnementId, UUID clientId, UUID planId,
                                 FrequenceFacturation frequence, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "abonnement.abonnement.souscrit.v1";
    }
}

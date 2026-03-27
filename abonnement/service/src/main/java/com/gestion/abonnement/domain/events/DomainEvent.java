package com.gestion.abonnement.domain.events;

import java.time.Instant;

public interface DomainEvent {
    String eventType();

    Instant occurredAt();
}

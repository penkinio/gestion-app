package com.gestion.ventes.domain.events;

import java.time.Instant;

public interface DomainEvent {
    String eventType();

    Instant occurredAt();
}

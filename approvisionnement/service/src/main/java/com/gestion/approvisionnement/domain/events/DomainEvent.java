package com.gestion.approvisionnement.domain.events;

import java.time.Instant;

public interface DomainEvent {
    String eventType();

    Instant occurredAt();
}

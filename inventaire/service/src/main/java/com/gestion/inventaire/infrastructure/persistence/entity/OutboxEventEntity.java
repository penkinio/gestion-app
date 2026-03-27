package com.gestion.inventaire.infrastructure.persistence.entity;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class OutboxEventEntity {
    private UUID id;
    private String aggregateType, eventType, payload;
    private UUID aggregateId;
    private boolean published;
    private OffsetDateTime createdAt;
}

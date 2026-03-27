package com.gestion.catalogue.infrastructure.persistence.entity;

import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class OutboxEventEntity {
    private UUID id;
    private String aggregateType;
    private UUID aggregateId;
    private String eventType;
    private String payload;  // JSON
    private boolean published;
    private OffsetDateTime createdAt;
}

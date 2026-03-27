package com.gestion.abonnement.infrastructure.persistence.entity;

import lombok.Data;

import java.util.UUID;

@Data
public class OutboxEventEntity {
    private UUID id, aggregateId;
    private String aggregateType, eventType, payload;
    private boolean published;
}

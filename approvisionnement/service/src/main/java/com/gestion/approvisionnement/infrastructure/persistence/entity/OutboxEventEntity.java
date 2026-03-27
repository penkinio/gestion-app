package com.gestion.approvisionnement.infrastructure.persistence.entity;

import lombok.Data;

import java.util.UUID;


@Data
public class OutboxEventEntity {
    private UUID id;
    private String aggregateType, eventType, payload;
    private UUID aggregateId;
    private boolean published;
}

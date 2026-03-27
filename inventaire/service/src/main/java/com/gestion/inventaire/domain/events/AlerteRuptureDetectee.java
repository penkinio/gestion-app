package com.gestion.inventaire.domain.events;

import com.gestion.inventaire.domain.valueobjects.Quantite;

import java.time.Instant;
import java.util.UUID;

public record AlerteRuptureDetectee(UUID produitId, Quantite quantiteActuelle,
                                    Quantite quantiteMin, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "inventaire.alerte.rupture.v1";
    }
}

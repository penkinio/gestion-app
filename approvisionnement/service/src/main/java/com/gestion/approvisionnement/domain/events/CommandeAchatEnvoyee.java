package com.gestion.approvisionnement.domain.events;

import java.time.Instant;
import java.util.UUID;

public record CommandeAchatEnvoyee(UUID commandeId, UUID fournisseurId,
                                   java.math.BigDecimal montantTTC, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "approvisionnement.commande_achat.envoyee.v1";
    }
}

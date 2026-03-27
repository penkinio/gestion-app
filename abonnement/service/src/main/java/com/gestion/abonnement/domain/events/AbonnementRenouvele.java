package com.gestion.abonnement.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record AbonnementRenouvele(UUID abonnementId, UUID clientId, BigDecimal montant,
                                  LocalDate nouvelleEcheance, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "abonnement.abonnement.renouvele.v1";
    }
}

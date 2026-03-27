package com.gestion.ventes.domain.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record FactureEmise(UUID factureId, UUID clientId, String numero,
                           BigDecimal montantTTC, LocalDate dateEcheance, Instant occurredAt) implements DomainEvent {

    @Override
    public String eventType() {
        return "ventes.facture.emise.v1";
    }
}

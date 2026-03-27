package com.gestion.approvisionnement.domain.events;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record LivraisonRecue(UUID commandeId, UUID fournisseurId,
                             List<ProduitRecu> produits, Instant occurredAt) implements DomainEvent {
    @Override
    public String eventType() {
        return "approvisionnement.livraison.recue.v1";
    }

    public record ProduitRecu(UUID produitId, UUID emplacementId,
                              java.math.BigDecimal quantite, String unite) {
    }
}

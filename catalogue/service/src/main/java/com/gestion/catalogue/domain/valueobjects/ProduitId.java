package com.gestion.catalogue.domain.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record ProduitId(UUID valeur) {
    public ProduitId {
        Objects.requireNonNull(valeur);
    }

    public static ProduitId generate() {
        return new ProduitId(UUID.randomUUID());
    }

    @Override
    public String toString() {
        return valeur.toString();
    }
}

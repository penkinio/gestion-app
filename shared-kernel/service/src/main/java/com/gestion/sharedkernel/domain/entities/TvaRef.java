package com.gestion.sharedkernel.domain.entities;

import java.math.BigDecimal;

public record TvaRef(Integer id, BigDecimal taux, String nom, boolean actif) {
    public static TvaRef of(Integer id, BigDecimal taux, String nom) {
        return new TvaRef(id, taux, nom, true);
    }
}

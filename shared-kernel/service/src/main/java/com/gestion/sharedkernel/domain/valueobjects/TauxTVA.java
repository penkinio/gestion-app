package com.gestion.sharedkernel.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record TauxTVA(BigDecimal taux) {
    public static TauxTVA of(BigDecimal t) {
        Objects.requireNonNull(t);
        if (t.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Taux TVA negatif");
        return new TauxTVA(t.setScale(2, RoundingMode.HALF_UP));
    }

    public Argent appliquerSur(Argent ht) {
        var mult = BigDecimal.ONE.add(taux.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        return ht.multiplier(mult);
    }

    public Argent montantTaxe(Argent ht) {
        return appliquerSur(ht).ajouter(ht.multiplier(BigDecimal.valueOf(-1)));
    }
}

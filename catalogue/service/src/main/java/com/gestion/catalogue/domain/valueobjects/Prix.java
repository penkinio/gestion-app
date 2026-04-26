package com.gestion.catalogue.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Prix(BigDecimal prixHT, BigDecimal tauxTVA) {
    private static final BigDecimal CENT = BigDecimal.valueOf(100);

    public static Prix of(BigDecimal ht, BigDecimal taux) {
        Objects.requireNonNull(ht);
        Objects.requireNonNull(taux);
        if (ht.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Prix HT negatif");
        return new Prix(ht.setScale(4, RoundingMode.HALF_UP), taux.setScale(2, RoundingMode.HALF_UP));
    }

    public BigDecimal calculerTTC() {
        return prixHT.multiply(BigDecimal.ONE.add(tauxTVA.divide(CENT, 4, RoundingMode.HALF_UP)))
                .setScale(4, RoundingMode.HALF_UP);
    }

    public Prix appliquerRemise(BigDecimal pct) {
        var c = BigDecimal.ONE.subtract(pct.divide(CENT, 4, RoundingMode.HALF_UP));
        return Prix.of(prixHT.multiply(c).setScale(4, RoundingMode.HALF_UP), tauxTVA);
    }
}

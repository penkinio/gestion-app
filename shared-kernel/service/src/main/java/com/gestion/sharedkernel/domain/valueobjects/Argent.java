package com.gestion.sharedkernel.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Argent(BigDecimal montant, String devise) {
    public static Argent of(BigDecimal m, String d) {
        Objects.requireNonNull(m);
        Objects.requireNonNull(d);
        return new Argent(m.setScale(4, RoundingMode.HALF_UP), d.toUpperCase());
    }

    public static Argent eur(BigDecimal m) {
        return of(m, "EUR");
    }

    public static Argent zero() {
        return eur(BigDecimal.ZERO);
    }

    public Argent ajouter(Argent a) {
        if (!devise.equals(a.devise)) throw new IllegalArgumentException("Devises incompatibles");
        return of(montant.add(a.montant), devise);
    }

    public Argent multiplier(BigDecimal c) {
        return of(montant.multiply(c).setScale(4, RoundingMode.HALF_UP), devise);
    }

    public boolean estPositif() {
        return montant.compareTo(BigDecimal.ZERO) > 0;
    }

    @Override
    public String toString() {
        return montant.toPlainString() + " " + devise;
    }
}

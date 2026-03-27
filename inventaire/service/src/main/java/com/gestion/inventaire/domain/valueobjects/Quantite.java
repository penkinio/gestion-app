package com.gestion.inventaire.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Quantite(BigDecimal valeur, String unite) {
    public static Quantite of(BigDecimal v, String u) {
        Objects.requireNonNull(v);
        Objects.requireNonNull(u);
        if (v.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Quantite negative");
        return new Quantite(v.setScale(3, RoundingMode.HALF_UP), u);
    }

    public static Quantite pieces(int n) {
        return of(BigDecimal.valueOf(n), "piece");
    }

    public Quantite ajouter(Quantite a) {
        if (!unite.equals(a.unite)) throw new IllegalArgumentException("Unites incompatibles");
        return of(valeur.add(a.valeur), unite);
    }

    public Quantite soustraire(Quantite a) {
        if (!unite.equals(a.unite)) throw new IllegalArgumentException("Unites incompatibles");
        var r = valeur.subtract(a.valeur);
        if (r.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Stock insuffisant");
        return of(r, unite);
    }

    public boolean inferieurOuEgal(Quantite a) {
        return valeur.compareTo(a.valeur) <= 0;
    }
}

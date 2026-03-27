package com.gestion.approvisionnement.domain.valueobjects;

import java.util.Objects;

public record Siret(String valeur) {
    public static Siret of(String v) {
        Objects.requireNonNull(v);
        var t = v.replaceAll("\\s", "");
        if (t.length() != 14 || !t.matches("\\d+")) throw new IllegalArgumentException("SIRET invalide: " + v);
        return new Siret(t);
    }

    public String getSiren() {
        return valeur.substring(0, 9);
    }

    @Override
    public String toString() {
        return valeur;
    }
}

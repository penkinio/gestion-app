package com.gestion.catalogue.domain.valueobjects;

import java.util.Objects;
import java.util.regex.Pattern;

public record Reference(String valeur) {
    private static final Pattern PATTERN = Pattern.compile("^[A-Z]{2,5}-\\d{3}$");

    public static Reference of(String v) {
        Objects.requireNonNull(v);
        var t = v.trim().toUpperCase();
        if (!PATTERN.matcher(t).matches()) throw new IllegalArgumentException("Format invalide: " + v);
        return new Reference(t);
    }

    @Override
    public String toString() {
        return valeur;
    }
}

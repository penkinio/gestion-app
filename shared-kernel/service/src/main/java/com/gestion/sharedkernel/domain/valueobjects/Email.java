package com.gestion.sharedkernel.domain.valueobjects;

import java.util.Objects;
import java.util.regex.Pattern;

public record Email(String valeur) {
    private static final Pattern P = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$");

    public static Email of(String v) {
        Objects.requireNonNull(v, "Email requis");
        String t = v.trim().toLowerCase();
        if (!P.matcher(t).matches()) throw new IllegalArgumentException("Email invalide: " + v);
        return new Email(t);
    }

    @Override
    public String toString() {
        return valeur;
    }
}

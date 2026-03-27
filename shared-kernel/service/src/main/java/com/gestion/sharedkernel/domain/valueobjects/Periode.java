package com.gestion.sharedkernel.domain.valueobjects;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public record Periode(LocalDate debut, LocalDate fin) {
    public static Periode of(LocalDate d, LocalDate f) {
        Objects.requireNonNull(d);
        Objects.requireNonNull(f);
        if (d.isAfter(f)) throw new IllegalArgumentException("Debut apres fin");
        return new Periode(d, f);
    }

    public boolean contient(LocalDate date) {
        return !date.isBefore(debut) && !date.isAfter(fin);
    }

    public long dureeEnJours() {
        return ChronoUnit.DAYS.between(debut, fin);
    }

    public boolean chevauche(Periode a) {
        return !fin.isBefore(a.debut) && !debut.isAfter(a.fin);
    }
}

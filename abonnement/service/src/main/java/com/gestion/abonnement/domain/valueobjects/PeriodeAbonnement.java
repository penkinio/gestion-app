package com.gestion.abonnement.domain.valueobjects;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;


public record PeriodeAbonnement(LocalDate debut, LocalDate fin) {
    public static PeriodeAbonnement of(LocalDate d, LocalDate f) {
        Objects.requireNonNull(d);
        Objects.requireNonNull(f);
        if (d.isAfter(f)) throw new IllegalArgumentException("Debut apres fin");
        return new PeriodeAbonnement(d, f);
    }

    public boolean estActive(LocalDate date) {
        return !date.isBefore(debut) && (fin == null || !date.isAfter(fin));
    }

    public long joursRestants(LocalDate date) {
        return fin != null ? ChronoUnit.DAYS.between(date, fin) : Long.MAX_VALUE;
    }
}

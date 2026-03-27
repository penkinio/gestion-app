package com.gestion.approvisionnement.domain.valueobjects;

import java.time.LocalDate;
import java.util.Objects;


public record ConditionsPaiement(int delaiJours, String modalite) {
    public static ConditionsPaiement of(int delai, String modalite) {
        Objects.requireNonNull(modalite);
        if (delai < 0) throw new IllegalArgumentException("Delai negatif");
        return new ConditionsPaiement(delai, modalite);
    }

    public LocalDate calculerEcheance(LocalDate dateFacture) {
        return dateFacture.plusDays(delaiJours);
    }

    @Override
    public String toString() {
        return delaiJours + " jours - " + modalite;
    }
}

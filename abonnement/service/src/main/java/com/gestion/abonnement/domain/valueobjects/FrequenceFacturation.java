package com.gestion.abonnement.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public enum FrequenceFacturation {
    MENSUEL(1), ANNUEL(12), BIENNAL(24);

    private final int mois;
    private final BigDecimal facteurMRR;

    FrequenceFacturation(int m) {
        this.mois = m;
        this.facteurMRR = BigDecimal.ONE.divide(BigDecimal.valueOf(m), 10, RoundingMode.HALF_UP);
    }

    public LocalDate prochainRenouvellement(LocalDate base) {
        return base.plusMonths(mois);
    }

    public BigDecimal facteurMRR() {
        return facteurMRR;
    }
}

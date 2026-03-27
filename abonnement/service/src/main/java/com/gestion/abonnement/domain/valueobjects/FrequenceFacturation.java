package com.gestion.abonnement.domain.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

public enum FrequenceFacturation {
    MENSUEL(1), ANNUEL(12), BIENNAL(24);

    private final int mois;

    FrequenceFacturation(int m) {
        this.mois = m;
    }

    public LocalDate prochainRenouvellement(LocalDate base) {
        return base.plusMonths(mois);
    }


    public BigDecimal facteurMRR() {
        return BigDecimal.ONE.divide(BigDecimal.valueOf(mois), 6, RoundingMode.HALF_UP);
    }
}

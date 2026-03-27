package com.gestion.inventaire.domain.valueobjects;

public enum NiveauStock {
    OK, ALERTE, RUPTURE, SURSTOCK;

    public static NiveauStock calculer(java.math.BigDecimal qte, java.math.BigDecimal min, java.math.BigDecimal max) {
        if (qte.compareTo(java.math.BigDecimal.ZERO) == 0) return RUPTURE;
        if (qte.compareTo(min) <= 0) return ALERTE;
        if (max != null && qte.compareTo(max) >= 0) return SURSTOCK;
        return OK;
    }
}

package com.gestion.abonnement.domain.aggregates;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;


@Getter
public class PlanAbonnement {
    private UUID id;
    private String code, nom, description;
    private BigDecimal prixMensuel, prixAnnuel;
    private Integer nbUtilisateursMax;
    private String niveauSupport;
    private boolean actif;

    public static PlanAbonnement creer(String code, String nom, BigDecimal mensuel, BigDecimal annuel) {
        var p = new PlanAbonnement();
        p.id = UUID.randomUUID();
        p.code = code;
        p.nom = nom;
        p.prixMensuel = mensuel;
        p.prixAnnuel = annuel;
        p.actif = true;
        return p;
    }

    private PlanAbonnement() {
        this.id = UUID.randomUUID();
    }

    public BigDecimal calculerPrix(com.gestion.abonnement.domain.valueobjects.FrequenceFacturation freq) {
        return switch (freq) {
            case MENSUEL -> prixMensuel;
            case ANNUEL -> prixAnnuel != null ? prixAnnuel : prixMensuel.multiply(BigDecimal.valueOf(12));
            case BIENNAL -> prixMensuel.multiply(BigDecimal.valueOf(22));
        };
    }


    public void desactiver() {
        this.actif = false;
    }
}

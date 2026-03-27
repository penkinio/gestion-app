package com.gestion.approvisionnement.application.commands;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;


public record CreerCommandeAchatCommand(
        @NotNull UUID fournisseurId,
        @NotEmpty List<LigneCmd> lignes
) {
    public record LigneCmd(
            @NotNull UUID produitId,
            @NotNull @DecimalMin("0.001") BigDecimal quantite,
            @NotNull @DecimalMin("0") BigDecimal prixUnitaireHt
    ) {
    }
}

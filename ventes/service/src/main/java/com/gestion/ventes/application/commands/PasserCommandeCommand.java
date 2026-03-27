package com.gestion.ventes.application.commands;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record PasserCommandeCommand(
        @NotNull UUID clientId,
        @NotBlank String adresseLivraison,
        @NotEmpty List<LigneCmd> lignes
) {
    public record LigneCmd(
            @NotNull UUID produitId,
            @NotBlank String nomProduit,
            @NotNull @DecimalMin("0.001") BigDecimal quantite,
            @NotNull BigDecimal prixUnitaireHT,
            @NotNull BigDecimal tauxTVA,
            @NotNull @DecimalMin("0") BigDecimal remisePct
    ) {
    }
}

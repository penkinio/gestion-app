package com.gestion.catalogue.application.commands;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreerProduitCommand(
        @NotBlank String reference,
        @NotBlank String nom,
        @NotNull @DecimalMin("0") BigDecimal prixAchatHT,
        @NotNull @DecimalMin("0") BigDecimal prixVenteHT,
        @NotNull UUID categorieId,
        @NotNull Integer tvaId,
        @NotBlank String unite
) {
}

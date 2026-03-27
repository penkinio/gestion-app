package com.gestion.inventaire.application.commands;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;


public record EntrerStockCommand(
        @NotNull UUID produitId,
        @NotNull UUID emplacementId,
        @NotNull @DecimalMin("0.001") BigDecimal quantite,
        @NotBlank String unite,
        String referenceDoc,
        String origineService
) {
}

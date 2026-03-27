package com.gestion.catalogue.application.commands;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record ModifierPrixCommand(
        @NotNull UUID produitId,
        @NotNull @DecimalMin("0") BigDecimal nouveauPrixHT,
        String motif
) {
}

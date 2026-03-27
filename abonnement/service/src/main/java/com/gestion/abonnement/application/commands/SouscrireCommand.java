package com.gestion.abonnement.application.commands;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;


public record SouscrireCommand(
        @NotNull UUID clientId,
        @NotNull UUID planId,
        @NotBlank String frequence,
        @NotNull @DecimalMin("0") BigDecimal promoPct,
        boolean trial
) {
}

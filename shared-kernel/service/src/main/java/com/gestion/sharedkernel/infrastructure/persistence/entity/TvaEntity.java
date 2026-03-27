package com.gestion.sharedkernel.infrastructure.persistence.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TvaEntity {
    private Integer id;
    private BigDecimal taux;
    private String nom, description;
    private boolean actif;
}

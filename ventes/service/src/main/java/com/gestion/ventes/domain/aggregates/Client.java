package com.gestion.ventes.domain.aggregates;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
public class Client {
    public enum TypeClient {PARTICULIER, PROFESSIONNEL, ASSOCIATION, ADMINISTRATION}

    private final UUID id;
    private String nom, email, telephone;
    private TypeClient typeClient;
    private BigDecimal remisePct;
    private BigDecimal plafondCredit;
    private BigDecimal soldeDu = BigDecimal.ZERO;
    private boolean actif;

    public static Client creer(String nom, String email, String tel, TypeClient type, BigDecimal remise) {
        return new Client(UUID.randomUUID(), nom, email, tel, type, remise);
    }

    private Client(UUID id, String nom, String email, String tel, TypeClient type, BigDecimal remise) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.telephone = tel;
        this.typeClient = type;
        this.remisePct = remise;
        this.actif = true;
    }

    private Client() {
        this.id = null;
    }

    public boolean peutCommander(BigDecimal montant) {
        return plafondCredit == null || soldeDu.add(montant).compareTo(plafondCredit) <= 0;
    }
}

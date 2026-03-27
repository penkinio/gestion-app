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
        var c = new Client();
        c.id2 = UUID.randomUUID();
        c.nom = nom;
        c.email = email;
        c.telephone = tel;
        c.typeClient = type;
        c.remisePct = remise;
        c.actif = true;
        return c;
    }

    private UUID id2;

    private Client() {
        this.id = id2;
    }

    public boolean peutCommander(BigDecimal montant) {
        return plafondCredit == null || soldeDu.add(montant).compareTo(plafondCredit) <= 0;
    }
}

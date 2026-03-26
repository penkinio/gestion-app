package com.gestion.sharedkernel.domain.valueobjects;
import java.util.Objects;

public record Adresse(String rue, String codePostal, String ville, String pays) {
    public static Adresse of(String rue, String cp, String ville, String pays) {
        return new Adresse(Objects.requireNonNull(rue), Objects.requireNonNull(cp),
                           Objects.requireNonNull(ville), pays != null ? pays : "France");
    }

    @Override
    public String toString() {
        return rue + ", " + codePostal + " " + ville + ", " + pays;
    }
}

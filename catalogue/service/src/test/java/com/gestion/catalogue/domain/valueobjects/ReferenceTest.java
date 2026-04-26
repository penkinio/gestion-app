package com.gestion.catalogue.domain.valueobjects;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReferenceTest {

    @Test
    void testReferenceValide() {
        assertDoesNotThrow(() -> Reference.of("LP-001"));
        assertDoesNotThrow(() -> Reference.of("PRD-123"));
        assertDoesNotThrow(() -> Reference.of("ABCDE-999"));
    }

    @Test
    void testReferenceInvalide() {
        // Trop court prefix
        assertThrows(IllegalArgumentException.class, () -> Reference.of("A-001"));
        // Trop long prefix
        assertThrows(IllegalArgumentException.class, () -> Reference.of("ABCDEF-001"));
        // Pas de tiret
        assertThrows(IllegalArgumentException.class, () -> Reference.of("LP001"));
        // Pas 3 chiffres
        assertThrows(IllegalArgumentException.class, () -> Reference.of("LP-01"));
        assertThrows(IllegalArgumentException.class, () -> Reference.of("LP-0001"));
        // Caracteres speciaux
        assertThrows(IllegalArgumentException.class, () -> Reference.of("L!-001"));
    }

    @Test
    void testNormalisation() {
        Reference ref = Reference.of(" lp-001 ");
        assertEquals("LP-001", ref.valeur());
    }
}

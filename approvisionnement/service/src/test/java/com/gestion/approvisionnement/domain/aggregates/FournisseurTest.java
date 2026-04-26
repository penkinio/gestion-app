package com.gestion.approvisionnement.domain.aggregates;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FournisseurTest {

    @Test
    void testCreerFournisseur() {
        String nom = "Test Supplier";
        String email = "test@supplier.com";
        String siret = "12345678901234";
        int delai = 30;
        String modalite = "VIREMENT";

        Fournisseur fournisseur = Fournisseur.creer(nom, email, siret, delai, modalite);

        assertNotNull(fournisseur.getId());
        assertEquals(nom, fournisseur.getNom());
        assertEquals(email, fournisseur.getEmail());
        assertEquals(siret, fournisseur.getSiret().valeur());
        assertEquals(delai, fournisseur.getConditions().delaiJours());
        assertTrue(fournisseur.isActif());
        assertTrue(fournisseur.getContacts().isEmpty());
    }

    @Test
    void testAjouterContact() {
        Fournisseur fournisseur = Fournisseur.creer("Nom", "email@test.com", "12345678901234", 30, "VIREMENT");

        fournisseur.ajouterContact("Jean Dupont", "jean@test.com", "Commercial");

        assertEquals(1, fournisseur.getContacts().size());
        Fournisseur.ContactFournisseur contact = fournisseur.getContacts().get(0);
        assertEquals("Jean Dupont", contact.nom());
        assertTrue(contact.principal());
    }

    @Test
    void testDesactiverFournisseur() {
        Fournisseur fournisseur = Fournisseur.creer("Nom", "email@test.com", "12345678901234", 30, "VIREMENT");
        assertTrue(fournisseur.isActif());

        fournisseur.desactiver();

        assertFalse(fournisseur.isActif());
    }
}

package com.gestion.ventes.domain.aggregates;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    @Test
    void testCreerClient() {
        Client client = Client.creer("Jean Dupont", "jean.dupont@email.com", "0123456789", Client.TypeClient.PARTICULIER, BigDecimal.ZERO);

        assertNotNull(client.getId());
        assertEquals("Jean Dupont", client.getNom());
        assertEquals("jean.dupont@email.com", client.getEmail());
        assertEquals(Client.TypeClient.PARTICULIER, client.getTypeClient());
        assertTrue(client.isActif());
    }

    @Test
    void testPeutCommander() {
        Client client = Client.creer("Entreprise X", "contact@x.com", "0123456789", Client.TypeClient.PROFESSIONNEL, BigDecimal.TEN);
        
        // No credit limit set
        assertTrue(client.peutCommander(BigDecimal.valueOf(1000000)));
        
        // Set credit limit
        setField(client, "plafondCredit", BigDecimal.valueOf(1000));
        assertTrue(client.peutCommander(BigDecimal.valueOf(500)));
        assertTrue(client.peutCommander(BigDecimal.valueOf(1000)));
        assertFalse(client.peutCommander(BigDecimal.valueOf(1001)));
        
        // Update balance
        setField(client, "soldeDu", BigDecimal.valueOf(800));
        assertTrue(client.peutCommander(BigDecimal.valueOf(200)));
        assertFalse(client.peutCommander(BigDecimal.valueOf(201)));
    }

    private void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

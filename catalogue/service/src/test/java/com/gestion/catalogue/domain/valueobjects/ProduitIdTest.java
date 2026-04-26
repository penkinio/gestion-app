package com.gestion.catalogue.domain.valueobjects;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class ProduitIdTest {

    @Test
    void testCreerProduitId() {
        UUID uuid = UUID.randomUUID();
        ProduitId id = new ProduitId(uuid);
        assertEquals(uuid, id.valeur());
    }

    @Test
    void testCreerProduitIdNull() {
        assertThrows(NullPointerException.class, () -> new ProduitId(null));
    }

    @Test
    void testGenerate() {
        ProduitId id = ProduitId.generate();
        assertNotNull(id.valeur());
    }

    @Test
    void testEquals() {
        UUID uuid = UUID.randomUUID();
        ProduitId id1 = new ProduitId(uuid);
        ProduitId id2 = new ProduitId(uuid);
        assertEquals(id1, id2);
        assertEquals(id1.hashCode(), id2.hashCode());
    }
}

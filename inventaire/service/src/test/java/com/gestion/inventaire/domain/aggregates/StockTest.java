package com.gestion.inventaire.domain.aggregates;

import com.gestion.inventaire.domain.events.AlerteRuptureDetectee;
import com.gestion.inventaire.domain.events.DomainEvent;
import com.gestion.inventaire.domain.events.StockMisAJour;
import com.gestion.inventaire.domain.valueobjects.NiveauStock;
import com.gestion.inventaire.domain.valueobjects.Quantite;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StockTest {

    @Test
    void testCreerStock() {
        UUID produitId = UUID.randomUUID();
        UUID emplacementId = UUID.randomUUID();
        Quantite min = Quantite.pieces(10);
        Quantite max = Quantite.pieces(100);

        Stock stock = Stock.creer(produitId, emplacementId, min, max);

        assertEquals(produitId, stock.getProduitId());
        assertEquals(emplacementId, stock.getEmplacementId());
        assertEquals(BigDecimal.ZERO.setScale(3), stock.getQuantite().valeur());
        assertEquals(min, stock.getQuantiteMin());
        assertEquals(max, stock.getQuantiteMax());
        assertEquals(NiveauStock.RUPTURE, stock.getNiveauStock());
    }

    @Test
    void testEntrerStock() {
        Stock stock = Stock.creer(UUID.randomUUID(), UUID.randomUUID(), Quantite.pieces(5), Quantite.pieces(50));
        Quantite entree = Quantite.pieces(20);

        stock.entrer(entree, "DOC-001");

        assertEquals(new BigDecimal("20.000"), stock.getQuantite().valeur());
        List<DomainEvent> events = stock.getAndClearEvents();
        assertEquals(1, events.size());
        assertTrue(events.get(0) instanceof StockMisAJour);
        assertEquals(NiveauStock.OK, stock.getNiveauStock());
    }

    @Test
    void testSortirStockEtAlerte() {
        Stock stock = Stock.reconstituer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Quantite.pieces(10), Quantite.pieces(5), Quantite.pieces(50), Quantite.pieces(0));

        stock.sortir(Quantite.pieces(6), "DOC-002");

        assertEquals(new BigDecimal("4.000"), stock.getQuantite().valeur());
        List<DomainEvent> events = stock.getAndClearEvents();
        // Expecting StockMisAJour AND AlerteRuptureDetectee
        assertEquals(2, events.size());
        assertTrue(events.get(0) instanceof StockMisAJour);
        assertTrue(events.get(1) instanceof AlerteRuptureDetectee);
        assertEquals(NiveauStock.ALERTE, stock.getNiveauStock());
    }

    @Test
    void testReservation() {
        Stock stock = Stock.reconstituer(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                Quantite.pieces(10), Quantite.pieces(5), Quantite.pieces(50), Quantite.pieces(0));

        stock.reserver(Quantite.pieces(8));
        assertEquals(new BigDecimal("8.000"), stock.getReservee().valeur());

        assertThrows(IllegalStateException.class, () -> stock.reserver(Quantite.pieces(3)));
    }
}

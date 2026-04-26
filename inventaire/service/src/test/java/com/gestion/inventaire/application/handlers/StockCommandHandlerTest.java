package com.gestion.inventaire.application.handlers;

import com.gestion.inventaire.application.commands.EntrerStockCommand;
import com.gestion.inventaire.application.commands.SortirStockCommand;
import com.gestion.inventaire.infrastructure.messaging.producer.InventaireEventProducer;
import com.gestion.inventaire.infrastructure.persistence.entity.StockEntity;
import com.gestion.inventaire.infrastructure.persistence.mapper.MouvementStockMapper;
import com.gestion.inventaire.infrastructure.persistence.mapper.StockMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockCommandHandlerTest {

    @Mock
    private StockMapper stockMapper;
    @Mock
    private MouvementStockMapper mouvementMapper;
    @Mock
    private InventaireEventProducer eventProducer;

    @InjectMocks
    private StockCommandHandler handler;

    @Test
    void testEntrerStock() {
        UUID produitId = UUID.randomUUID();
        UUID emplacementId = UUID.randomUUID();
        EntrerStockCommand cmd = new EntrerStockCommand(produitId, emplacementId, new BigDecimal("10"), "piece", "DOC1", "CATALOGUE");

        StockEntity entity = new StockEntity();
        entity.setId(UUID.randomUUID());
        entity.setProduitId(produitId);
        entity.setEmplacementId(emplacementId);
        entity.setQuantite(BigDecimal.ZERO);
        entity.setQuantiteMin(BigDecimal.ONE);
        entity.setUnite("piece");
        entity.setReservee(BigDecimal.ZERO);

        when(stockMapper.findByProduitEtEmplacement(produitId, emplacementId)).thenReturn(Optional.of(entity));

        handler.entrer(cmd);

        verify(stockMapper).update(any());
        verify(mouvementMapper).insert(any());
        verify(eventProducer, atLeastOnce()).publierDansOutbox(any());
    }

    @Test
    void testSortirStock() {
        UUID produitId = UUID.randomUUID();
        UUID emplacementId = UUID.randomUUID();
        SortirStockCommand cmd = new SortirStockCommand(produitId, emplacementId, new BigDecimal("5"), "piece", "DOC2", "VENTES");

        StockEntity entity = new StockEntity();
        entity.setId(UUID.randomUUID());
        entity.setProduitId(produitId);
        entity.setEmplacementId(emplacementId);
        entity.setQuantite(new BigDecimal("10"));
        entity.setQuantiteMin(BigDecimal.ONE);
        entity.setUnite("piece");
        entity.setReservee(BigDecimal.ZERO);

        when(stockMapper.findByProduitEtEmplacement(produitId, emplacementId)).thenReturn(Optional.of(entity));

        handler.sortir(cmd);

        verify(stockMapper).update(any());
        verify(mouvementMapper).insert(any());
        verify(eventProducer, atLeastOnce()).publierDansOutbox(any());
    }
}

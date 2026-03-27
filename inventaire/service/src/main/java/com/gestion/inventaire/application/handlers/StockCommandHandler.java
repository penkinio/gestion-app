package com.gestion.inventaire.application.handlers;

import com.gestion.inventaire.application.commands.*;
import com.gestion.inventaire.domain.aggregates.Stock;
import com.gestion.inventaire.domain.valueobjects.Quantite;
import com.gestion.inventaire.infrastructure.messaging.producer.InventaireEventProducer;
import com.gestion.inventaire.infrastructure.persistence.entity.*;
import com.gestion.inventaire.infrastructure.persistence.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class StockCommandHandler {
    private final StockMapper stockMapper;
    private final MouvementStockMapper mouvementMapper;
    private final InventaireEventProducer eventProducer;

    @Transactional
    public void entrer(EntrerStockCommand cmd) {
        var entity = stockMapper.findByProduitEtEmplacement(cmd.produitId(), cmd.emplacementId())
                .orElseThrow(() -> new IllegalStateException("Stock introuvable pour ce produit/emplacement"));
        var stock = toAggregate(entity);
        stock.entrer(Quantite.of(cmd.quantite(), cmd.unite()), cmd.referenceDoc());
        stockMapper.update(toEntity(stock, entity));
        enregistrerMouvement(cmd.produitId(), null, cmd.emplacementId(), cmd.quantite(), cmd.unite(), "ENTREE", cmd.referenceDoc(), cmd.origineService());
        stock.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
    }


    @Transactional
    public void sortir(SortirStockCommand cmd) {
        var entity = stockMapper.findByProduitEtEmplacement(cmd.produitId(), cmd.emplacementId())
                .orElseThrow(() -> new IllegalStateException("Stock introuvable pour ce produit/emplacement"));
        var stock = toAggregate(entity);
        stock.sortir(Quantite.of(cmd.quantite(), cmd.unite()), cmd.referenceDoc());
        stockMapper.update(toEntity(stock, entity));
        enregistrerMouvement(cmd.produitId(), cmd.emplacementId(), null, cmd.quantite(), cmd.unite(), "SORTIE", cmd.referenceDoc(), cmd.origineService());
        stock.getAndClearEvents().forEach(eventProducer::publierDansOutbox);
    }

    private void enregistrerMouvement(UUID pId, UUID src, UUID dst, java.math.BigDecimal qte,
                                      String unite, String type, String ref, String origine) {
        var m = new MouvementStockEntity();
        m.setId(UUID.randomUUID());
        m.setProduitId(pId);
        m.setEmplacementSrcId(src);
        m.setEmplacementDstId(dst);
        m.setQuantite(qte);
        m.setTypeMouvement(type);
        m.setReferenceDoc(ref);
        m.setOrigineService(origine);
        mouvementMapper.insert(m);
    }


    private Stock toAggregate(StockEntity e) {
        return Stock.reconstituer(e.getId(), e.getProduitId(), e.getEmplacementId(),
                Quantite.of(e.getQuantite(), e.getUnite()),
                Quantite.of(e.getQuantiteMin(), e.getUnite()),
                e.getQuantiteMax() != null ? Quantite.of(e.getQuantiteMax(), e.getUnite()) : null,
                Quantite.of(e.getReservee(), e.getUnite()));
    }


    private StockEntity toEntity(Stock s, StockEntity orig) {
        orig.setQuantite(s.getQuantite().valeur());
        orig.setReservee(s.getReservee().valeur());
        return orig;
    }
}

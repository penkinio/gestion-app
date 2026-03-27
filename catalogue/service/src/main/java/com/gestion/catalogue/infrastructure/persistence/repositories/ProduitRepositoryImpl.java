package com.gestion.catalogue.infrastructure.persistence.repositories;

import com.gestion.catalogue.domain.aggregates.Produit;
import com.gestion.catalogue.domain.repositories.ProduitRepository;
import com.gestion.catalogue.domain.valueobjects.*;
import com.gestion.catalogue.infrastructure.persistence.entity.ProduitEntity;
import com.gestion.catalogue.infrastructure.persistence.mapper.ProduitMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class ProduitRepositoryImpl implements ProduitRepository {

    private final ProduitMapper mapper;

    @Override
    public Produit sauvegarder(Produit produit) {
        var entity = toEntity(produit);
        if (produit.getVersion() == 0) {
            mapper.insert(entity);
        } else {
            int updated = mapper.update(entity);
            if (updated == 0) throw new IllegalStateException("Conflit de version sur Produit " + produit.getId());
        }
        return produit;
    }

    @Override
    public Optional<Produit> trouverParId(ProduitId id) {
        return mapper.findById(id.valeur()).map(this::toDomain);
    }

    @Override
    public Optional<Produit> trouverParReference(Reference ref) {
        return mapper.findByReference(ref.valeur()).map(this::toDomain);
    }

    @Override
    public List<Produit> rechercherParCategorie(UUID categorieId) {
        return mapper.findByCategorie(categorieId).stream().map(this::toDomain).toList();
    }

    @Override
    public List<Produit> rechercherParNom(String nom) {
        return mapper.searchByNom(nom).stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existeParReference(Reference ref) {
        return mapper.existsByReference(ref.valeur());
    }

    private Produit toDomain(ProduitEntity e) {
        return Produit.reconstituer(
                e.getId(), e.getReference(), e.getNom(),
                Prix.of(e.getPrixVenteHt(), java.math.BigDecimal.valueOf(20)),
                e.getCategorieId(), e.getTvaId(), e.getUnite(),
                e.isActif(), e.getVersion()
        );
    }

    private ProduitEntity toEntity(Produit p) {
        var e = new ProduitEntity();
        e.setId(p.getId().valeur());
        e.setReference(p.getReference().valeur());
        e.setNom(p.getNom());
        e.setCategorieId(p.getCategorieId());
        e.setTvaId(p.getTvaId());
        e.setPrixVenteHt(p.getPrix().prixHT());
        e.setPrixAchatHt(p.getPrix().prixHT());
        e.setUnite(p.getUnite());
        e.setActif(p.isActif());
        e.setVersion(p.getVersion());
        return e;
    }
}

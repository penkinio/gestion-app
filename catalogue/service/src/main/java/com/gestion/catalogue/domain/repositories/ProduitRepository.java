package com.gestion.catalogue.domain.repositories;

import com.gestion.catalogue.domain.aggregates.Produit;
import com.gestion.catalogue.domain.valueobjects.*;

import java.util.*;


public interface ProduitRepository {
    Produit sauvegarder(Produit produit);

    Optional<Produit> trouverParId(ProduitId id);

    Optional<Produit> trouverParReference(Reference reference);

    List<Produit> rechercherParCategorie(UUID categorieId);

    List<Produit> rechercherParNom(String nom);

    boolean existeParReference(Reference reference);
}

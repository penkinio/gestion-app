package com.gestion.catalogue.infrastructure.persistence.mapper;

import com.gestion.catalogue.infrastructure.persistence.entity.ProduitEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Mapper
public interface ProduitMapper {

    @Select("SELECT * FROM cat.produit WHERE id = " +
            "#{id typeHandler=\"com.gestion.catalogue.application.handlers.UUIDTypeHandler\"} AND actif = true")
    @ResultMap("produitResultMap")
    Optional<ProduitEntity> findById(UUID id);

    @Select("SELECT * FROM cat.produit WHERE reference = #{reference} AND actif = true")
    @ResultMap("produitResultMap")
    Optional<ProduitEntity> findByReference(String reference);

    @Select("""
            SELECT * FROM cat.produit
            WHERE categorie_id = #{categorieId typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"} 
              AND actif = true
            ORDER BY nom
            """)
    @ResultMap("produitResultMap")
    List<ProduitEntity> findByCategorie(UUID categorieId);

    @Select("""
            SELECT * FROM cat.produit
            WHERE actif = true AND nom ILIKE '%' || #{nom} || '%'
            ORDER BY nom LIMIT 50
            """)
    @ResultMap("produitResultMap")
    List<ProduitEntity> searchByNom(String nom);

    @Select("SELECT COUNT(1) > 0 FROM cat.produit WHERE reference = #{reference}")
    boolean existsByReference(String reference);

    @Insert("""
            INSERT INTO cat.produit
                (id, reference, nom, categorie_id, tva_id, prix_achat_ht, prix_vente_ht, unite, actif, version)
            VALUES
                (#{id typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"}, #{reference}, #{nom}, 
                 #{categorieId typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"}, 
                 #{tvaId typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"},
                 #{prixAchatHt}, #{prixVenteHt}, #{unite}, #{actif}, #{version})
            """)
    void insert(ProduitEntity entity);

    @Update("""
            UPDATE cat.produit
            SET prix_vente_ht = #{prixVenteHt},
                actif         = #{actif},
                version       = #{version},
                updated_at    = NOW()
            WHERE id = #{id typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"} 
              AND version = #{version} - 1
            """)
    int update(ProduitEntity entity);
}

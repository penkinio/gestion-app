package com.gestion.approvisionnement.infrastructure.persistence.mapper;

import com.gestion.approvisionnement.infrastructure.persistence.entity.FournisseurEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;


@Mapper
public interface FournisseurMapper {
    @Select("SELECT * FROM appro.fournisseur " +
            "WHERE id = #{id typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler}")
    Optional<FournisseurEntity> findById(UUID id);

    @Select("SELECT * FROM appro.fournisseur WHERE actif = true ORDER BY nom")
    List<FournisseurEntity> findAllActifs();

    @Select("SELECT f.* FROM appro.fournisseur f JOIN appro.fournisseur_produit fp ON fp.fournisseur_id=f.id " +
            "WHERE fp.produit_id=#{produitId typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler} " +
            "AND fp.actif=true ORDER BY fp.prix")
    List<FournisseurEntity> findByProduit(UUID produitId);

    @Insert("INSERT INTO appro.fournisseur(id,nom,email,siret,conditions_paiement,delai_paiement_jours,actif) " +
            "VALUES(#{id typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler}," +
            "#{nom},#{email},#{siret},#{conditionsPaiement},#{delaiPaiementJours},#{actif})")
    void insert(FournisseurEntity e);

    @Update("UPDATE appro.fournisseur SET nom=#{nom},email=#{email},actif=#{actif},updated_at=NOW() " +
            "WHERE id=#{id typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler}")
    void update(FournisseurEntity e);
}

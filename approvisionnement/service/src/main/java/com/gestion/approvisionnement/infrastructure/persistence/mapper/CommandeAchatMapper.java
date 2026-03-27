package com.gestion.approvisionnement.infrastructure.persistence.mapper;

import com.gestion.approvisionnement.infrastructure.persistence.entity.*;
import org.apache.ibatis.annotations.*;

import java.util.*;


@Mapper
public interface CommandeAchatMapper {
    @Select("SELECT * FROM appro.commande_achat " +
            "WHERE id = #{id typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}")
    Optional<CommandeAchatEntity> findById(UUID id);

    @Select("SELECT * FROM appro.commande_achat WHERE numero = #{numero}")
    Optional<CommandeAchatEntity> findByNumero(String numero);

    @Select("SELECT * FROM appro.commande_achat " +
            "WHERE fournisseur_id = #{fId typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler} " +
            "ORDER BY date_commande DESC")
    List<CommandeAchatEntity> findByFournisseur(UUID fId);

    @Select("SELECT * FROM appro.commande_achat WHERE statut = #{statut} ORDER BY date_commande DESC")
    List<CommandeAchatEntity> findByStatut(String statut);

    @Insert("INSERT INTO appro.commande_achat(id,numero,fournisseur_id,statut,montant_ht,montant_ttc)" +
            " VALUES(#{id typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler},#{numero}," +
            "#{fournisseurId typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler},#{statut}," +
            "#{montantHt},#{montantTtc})")
    void insert(CommandeAchatEntity e);

    @Update("UPDATE appro.commande_achat " +
            "SET statut=#{statut},montant_ht=#{montantHt},montant_ttc=#{montantTtc},date_livraison_reelle=#{dateLivraisonReelle},updated_at=NOW()" +
            " WHERE id=#{id typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}")
    void update(CommandeAchatEntity e);

    @Select("SELECT * FROM appro.ligne_commande_achat " +
            "WHERE commande_achat_id = #{commandeId typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}")
    List<LigneCommandeAchatEntity> findLignes(UUID commandeId);

    @Insert("INSERT INTO appro.ligne_commande_achat(id,commande_achat_id,produit_id,quantite_commandee,prix_unitaire_ht,quantite_recue,statut_ligne) " +
            "VALUES(#{id typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}," +
            "#{commandeAchatId typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}," +
            "#{produitId typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}," +
            "#{quantiteCommandee},#{prixUnitaireHt},#{quantiteRecue},#{statutLigne})")
    void insertLigne(LigneCommandeAchatEntity e);

    @Update("UPDATE appro.ligne_commande_achat " +
            "SET quantite_recue=#{quantiteRecue},statut_ligne=#{statutLigne} " +
            "WHERE id=#{id typeHandler=com.gestion.approvisionnement.application.handlers.UUIDTypeHandler}")
    void updateLigne(LigneCommandeAchatEntity e);
}

package com.gestion.ventes.infrastructure.persistence.mapper;
import com.gestion.ventes.infrastructure.persistence.entity.*;
import org.apache.ibatis.annotations.*;
import java.util.*;

@Mapper
public interface CommandeClientMapper {
    @Select("SELECT * FROM ven.commande_client WHERE id = #{id}")
    Optional<CommandeClientEntity> findById(UUID id);
    @Select("SELECT * FROM ven.commande_client WHERE client_id = #{clientId} ORDER BY date_commande DESC")
    List<CommandeClientEntity> findByClient(UUID clientId);
    @Select("SELECT * FROM ven.commande_client WHERE statut = #{statut} ORDER BY date_commande DESC")
    List<CommandeClientEntity> findByStatut(String statut);
    @Insert("INSERT INTO ven.commande_client(id,numero,client_id,statut,adresse_livraison) VALUES(#{id},#{numero},#{clientId},#{statut},#{adresseLivraison})")
    void insert(CommandeClientEntity e);
    @Update("UPDATE ven.commande_client SET statut=#{statut},date_livraison_reelle=#{dateLivraisonReelle},updated_at=NOW() WHERE id=#{id}")
    void update(CommandeClientEntity e);
    @Select("SELECT * FROM ven.ligne_commande WHERE commande_client_id = #{commandeId}")
    List<LigneCommandeEntity> findLignes(UUID commandeId);
    @Insert("INSERT INTO ven.ligne_commande(id,commande_client_id,produit_id,nom_produit,quantite,prix_unitaire_ht,taux_tva,remise_pct) VALUES(#{id},#{commandeClientId},#{produitId},#{nomProduit},#{quantite},#{prixUnitaireHt},#{tauxTva},#{remisePct})")
    void insertLigne(LigneCommandeEntity e);
}

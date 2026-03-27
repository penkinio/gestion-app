package com.gestion.ventes.infrastructure.persistence.mapper;

import com.gestion.ventes.infrastructure.persistence.entity.*;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface FactureMapper {
    @Select("SELECT * FROM ven.facture " +
            "WHERE id = #{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}")
    Optional<FactureEntity> findById(UUID id);

    @Select("SELECT * FROM ven.facture " +
            "WHERE client_id = #{clientId typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"} " +
            "ORDER BY date_emission DESC")
    List<FactureEntity> findByClient(UUID clientId);

    @Select("SELECT * FROM ven.facture WHERE statut = #{statut} ORDER BY date_echeance")
    List<FactureEntity> findByStatut(String statut);

    @Select("SELECT * FROM ven.facture WHERE statut NOT IN (''PAYEE'',''ANNULEE'') AND date_echeance < CURRENT_DATE " +
            "ORDER BY date_echeance")
    List<FactureEntity> findEnRetard();

    @Insert("INSERT INTO ven.facture(id,numero,commande_client_id,client_id,date_emission,date_echeance," +
            "montant_ht,montant_tva,montant_ttc,statut) " +
            "VALUES(#{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}," +
            "#{numero},#{commandeClientId typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}," +
            "#{clientId typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}," +
            "#{dateEmission},#{dateEcheance},#{montantHt},#{montantTva},#{montantTtc},#{statut})")
    void insert(FactureEntity e);

    @Update("UPDATE ven.facture SET statut=#{statut},updated_at=NOW() " +
            "WHERE id=#{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}")
    void updateStatut(FactureEntity e);

    @Select("SELECT * FROM ven.paiement " +
            "WHERE facture_id = #{factureId typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}")
    List<PaiementEntity> findPaiements(UUID factureId);

    @Insert("INSERT INTO ven.paiement(id,facture_id,date_paiement,montant,mode_paiement,reference) " +
            "VALUES(#{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}," +
            "#{factureId typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}," +
            "#{datePaiement},#{montant},#{modePaiement},#{reference})")
    void insertPaiement(PaiementEntity e);
}

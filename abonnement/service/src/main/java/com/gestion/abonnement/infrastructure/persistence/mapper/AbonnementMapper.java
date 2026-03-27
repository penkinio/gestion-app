package com.gestion.abonnement.infrastructure.persistence.mapper;

import com.gestion.abonnement.infrastructure.persistence.entity.*;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.*;


@Mapper
public interface AbonnementMapper {
    //@Select("SELECT * FROM abn.abonnement WHERE id = #{id}")
    Optional<AbonnementEntity> findById(UUID id);

    //@Select("SELECT * FROM abn.abonnement WHERE client_id = #{clientId}")
    List<AbonnementEntity> findByClient(UUID clientId);

    //@Select("SELECT * FROM abn.abonnement WHERE statut = #{statut} ORDER BY numero")
    List<AbonnementEntity> findByStatut(String statut);

    //@Select("SELECT * FROM abn.abonnement WHERE statut = ''ACTIF'' AND renouvellement_auto = true AND prochaine_facturation <= #{date}")
    List<AbonnementEntity> findDusAuRenouvellement(LocalDate date);

    //@Insert("INSERT INTO abn.abonnement(id,numero,client_id,plan_id,statut,frequence,date_debut,prochaine_facturation,montant_periodicite,promo_pct,renouvellement_auto,nb_echecs_paiement) VALUES(#{id},#{numero},#{clientId},#{planId},#{statut},#{frequence},#{dateDebut},#{prochaineFacturation},#{montantPeriodicite},#{promoPct},#{renouvellementAuto},#{nbEchecsPaiement})")
    void insert(AbonnementEntity e);

    //@Update("UPDATE abn.abonnement SET statut=#{statut},prochaine_facturation=#{prochaineFacturation},nb_echecs_paiement=#{nbEchecsPaiement},updated_at=NOW() WHERE id=#{id}")
    void update(AbonnementEntity e);

    //@Select("SELECT * FROM abn.paiement_abonnement WHERE abonnement_id = #{abonnementId} ORDER BY date_paiement DESC")
    List<PaiementAbonnementEntity> findPaiements(UUID abonnementId);

    //@Insert("INSERT INTO abn.paiement_abonnement(id,abonnement_id,date_paiement,date_periode_debut,date_periode_fin,montant,statut,mode_paiement,reference,tentative_num) VALUES(#{id},#{abonnementId},#{datePaiement},#{datePeriodeDebut},#{datePeriodeFin},#{montant},#{statut},#{modePaiement},#{reference},#{tentativeNum})")
    void insertPaiement(PaiementAbonnementEntity e);

    //@Update("UPDATE abn.paiement_abonnement SET statut=#{statut} WHERE id=#{id}")
    void updateStatutPaiement(PaiementAbonnementEntity e);

    //@Delete("DELETE FROM abn.abonnement WHERE id = #{id}")
    void deleteById(UUID id);
}
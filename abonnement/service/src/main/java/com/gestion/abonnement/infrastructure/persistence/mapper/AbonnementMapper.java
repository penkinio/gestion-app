package com.gestion.abonnement.infrastructure.persistence.mapper;

import com.gestion.abonnement.infrastructure.persistence.entity.*;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.*;


@Mapper
public interface AbonnementMapper {
    Optional<AbonnementEntity> findById(UUID id);

    List<AbonnementEntity> findByClient(UUID clientId);

    List<AbonnementEntity> findByStatut(String statut);

    List<AbonnementEntity> findDusAuRenouvellement(LocalDate date);

    List<AbonnementEntity> findAll();

    void insert(AbonnementEntity e);

    void update(AbonnementEntity e);

    List<PaiementAbonnementEntity> findPaiements(UUID abonnementId);

    void insertPaiement(PaiementAbonnementEntity e);

    void updateStatutPaiement(PaiementAbonnementEntity e);

    void deleteById(UUID id);
}
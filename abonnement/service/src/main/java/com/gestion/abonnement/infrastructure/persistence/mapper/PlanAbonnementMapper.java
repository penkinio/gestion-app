package com.gestion.abonnement.infrastructure.persistence.mapper;

import com.gestion.abonnement.infrastructure.persistence.entity.PlanAbonnementEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;


@Mapper
public interface PlanAbonnementMapper {
    @Select("SELECT * FROM abn.plan_abonnement WHERE actif = true ORDER BY prix_mensuel")
    List<PlanAbonnementEntity> findAll();

    @Select("SELECT * FROM abn.plan_abonnement " +
            "WHERE id = #{id typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler}")
    Optional<PlanAbonnementEntity> findById(UUID id);

    @Select("SELECT * FROM abn.plan_abonnement WHERE code = #{code}")
    Optional<PlanAbonnementEntity> findByCode(String code);
}

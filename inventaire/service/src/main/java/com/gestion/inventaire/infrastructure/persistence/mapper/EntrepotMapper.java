package com.gestion.inventaire.infrastructure.persistence.mapper;

import com.gestion.inventaire.infrastructure.persistence.entity.*;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface EntrepotMapper {
    @Select("SELECT * FROM inv.entrepot WHERE actif = true ORDER BY nom")
    List<EntrepotEntity> findAll();

    @Select("SELECT * FROM inv.entrepot " +
            "WHERE id = #{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}")
    Optional<EntrepotEntity> findById(UUID id);

    @Select("SELECT * FROM inv.emplacement " +
            "WHERE entrepot_id = #{entrepotId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler} " +
            "AND actif = true")
    List<EmplacementEntity> findEmplacements(UUID entrepotId);

    @Select("SELECT * FROM inv.emplacement " +
            "WHERE id = #{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}")
    Optional<EmplacementEntity> findEmplacementById(UUID id);
}

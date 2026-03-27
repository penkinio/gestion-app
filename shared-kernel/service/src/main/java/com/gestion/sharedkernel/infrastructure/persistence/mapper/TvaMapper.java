package com.gestion.sharedkernel.infrastructure.persistence.mapper;

import com.gestion.sharedkernel.infrastructure.persistence.entity.TvaEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface TvaMapper {
    @Select("SELECT * FROM sk.tva " +
            "WHERE id = #{id typeHandler=\"com.gestion.sharedkernel.application.handlers.IntegerTypeHandler\"}" +
            " AND actif = true")
    Optional<TvaEntity> findById(Integer id);

    @Select("SELECT * FROM sk.tva WHERE actif = true ORDER BY taux")
    List<TvaEntity> findAll();
}

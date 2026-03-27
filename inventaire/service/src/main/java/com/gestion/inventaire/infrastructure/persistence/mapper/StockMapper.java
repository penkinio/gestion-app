package com.gestion.inventaire.infrastructure.persistence.mapper;

import com.gestion.inventaire.infrastructure.persistence.entity.StockEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface StockMapper {
    @Select("SELECT * FROM inv.stock " +
            "WHERE id = #{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}")
    Optional<StockEntity> findById(UUID id);

    @Select("SELECT * FROM inv.stock " +
            "WHERE produit_id = #{produitId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}")
    List<StockEntity> findByProduit(UUID produitId);

    @Select("SELECT * FROM inv.stock " +
            "WHERE emplacement_id = #{emplacementId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}")
    List<StockEntity> findByEmplacement(UUID emplacementId);

    @Select("SELECT * FROM inv.stock " +
            "WHERE produit_id = #{pId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"} " +
            "AND emplacement_id = #{eId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}")
    Optional<StockEntity> findByProduitEtEmplacement(@Param("pId") UUID pId, @Param("eId") UUID eId);

    @Select("SELECT s.* FROM inv.stock s WHERE s.quantite <= s.quantite_min AND s.quantite > 0")
    List<StockEntity> findEnAlerte();

    @Select("SELECT s.* FROM inv.stock s WHERE s.quantite = 0")
    List<StockEntity> findEnRupture();

    @Insert("INSERT INTO inv.stock(id,produit_id,emplacement_id,quantite,quantite_min,quantite_max,reservee) " +
            "VALUES(#{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}," +
            "#{produitId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}," +
            "#{emplacementId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}," +
            "#{quantite},#{quantiteMin},#{quantiteMax},#{reservee})")
    void insert(StockEntity e);

    @Update("UPDATE inv.stock SET quantite=#{quantite},reservee=#{reservee},updated_at=NOW() " +
            "WHERE id=#{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler\"}")
    void update(StockEntity e);
}

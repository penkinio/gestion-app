package com.gestion.inventaire.infrastructure.persistence.mapper;

import com.gestion.inventaire.infrastructure.persistence.entity.MouvementStockEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface MouvementStockMapper {
    @Select("SELECT * FROM inv.mouvement_stock " +
            "WHERE produit_id = #{produitId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler} " +
            "ORDER BY date_mouvement DESC LIMIT #{limit}")
    List<MouvementStockEntity> findByProduit(@Param("produitId") UUID produitId, @Param("limit") int limit);

    @Select("SELECT * FROM inv.mouvement_stock WHERE type_mouvement = #{type} ORDER BY date_mouvement DESC LIMIT 100")
    List<MouvementStockEntity> findByType(String type);

    @Insert("INSERT INTO inv.mouvement_stock(id,produit_id,emplacement_src_id,emplacement_dst_id," +
            "quantite,type_mouvement,reference_doc,origine_service,notes,effectue_par) " +
            "VALUES(#{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}," +
            "#{produitId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}," +
            "#{emplacementSrcId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}," +
            "#{emplacementDstId typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}," +
            "#{quantite},#{typeMouvement},#{referenceDoc},#{origineService},#{notes}," +
            "#{effectuePar typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler})")
    void insert(MouvementStockEntity e);
}

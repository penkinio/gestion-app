package com.gestion.inventaire.infrastructure.persistence.mapper;

import com.gestion.inventaire.infrastructure.persistence.entity.ProduitRefEntity;
import org.apache.ibatis.annotations.*;

import java.util.Optional;
import java.util.UUID;

@Mapper
public interface ProduitRefMapper {
    @Select("SELECT * FROM inv.produit_ref " +
            "WHERE id = #{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}")
    Optional<ProduitRefEntity> findById(UUID id);

    @Insert("INSERT INTO inv.produit_ref(id,reference,nom,unite)" +
            " VALUES(#{id typeHandler=\"com.gestion.inventaire.application.handlers.UUIDTypeHandler}," +
            "#{reference},#{nom},#{unite}) " +
            "ON CONFLICT(id) DO UPDATE SET reference=EXCLUDED.reference,nom=EXCLUDED.nom,synced_at=NOW()")
    void upsert(ProduitRefEntity e);
}

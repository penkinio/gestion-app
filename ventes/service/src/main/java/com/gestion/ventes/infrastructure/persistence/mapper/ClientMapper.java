package com.gestion.ventes.infrastructure.persistence.mapper;

import com.gestion.ventes.infrastructure.persistence.entity.ClientEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface ClientMapper {
    @Select("SELECT * FROM ven.client " +
            "WHERE id = #{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}")
    Optional<ClientEntity> findById(UUID id);

    @Select("SELECT * FROM ven.client WHERE email = #{email}")
    Optional<ClientEntity> findByEmail(String email);

    @Select("SELECT * FROM ven.client WHERE actif = true ORDER BY nom")
    List<ClientEntity> findAllActifs();

    @Select("SELECT * FROM ven.client WHERE type_client = #{type} AND actif = true")
    List<ClientEntity> findByType(String type);

    @Insert("INSERT INTO ven.client(id,nom,prenom,email,telephone,type_client,remise_pct,plafond_credit,actif) " +
            "VALUES(#{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}," +
            "#{nom},#{prenom},#{email},#{telephone},#{typeClient},#{remisePct},#{plafondCredit},#{actif})")
    void insert(ClientEntity e);

    @Update("UPDATE ven.client SET " +
            "nom=#{nom},email=#{email},remise_pct=#{remisePct},solde_du=#{soldeDu},actif=#{actif},updated_at=NOW() " +
            "WHERE id=#{id typeHandler=\"com.gestion.ventes.application.handlers.UUIDTypeHandler\"}")
    void update(ClientEntity e);
}

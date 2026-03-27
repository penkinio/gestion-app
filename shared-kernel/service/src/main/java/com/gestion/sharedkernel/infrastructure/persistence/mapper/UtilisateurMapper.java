package com.gestion.sharedkernel.infrastructure.persistence.mapper;

import com.gestion.sharedkernel.infrastructure.persistence.entity.UtilisateurEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;

@Mapper
public interface UtilisateurMapper {
    @Select("SELECT * FROM sk.utilisateur " +
            "WHERE id = #{id typeHandler=\"com.gestion.sharedkernel.application.handlers.UUIDTypeHandler\"}")
    Optional<UtilisateurEntity> findById(UUID id);

    @Select("SELECT * FROM sk.utilisateur WHERE email = #{email} AND actif = true")
    Optional<UtilisateurEntity> findByEmail(String email);

    @Select("SELECT * FROM sk.utilisateur WHERE actif = true ORDER BY nom")
    List<UtilisateurEntity> findAllActifs();

    @Select("SELECT * FROM sk.utilisateur WHERE role = #{role} AND actif = true")
    List<UtilisateurEntity> findByRole(String role);

    @Insert("INSERT INTO sk.utilisateur(id,nom,prenom,email,role,mot_de_passe_hash,actif) " +
            "VALUES(#{id typeHandler=\"com.gestion.sharedkernel.application.handlers.UUIDTypeHandler\"}," +
            "#{nom},#{prenom},#{email},#{role},#{motDePasseHash},#{actif})")
    void insert(UtilisateurEntity e);

    @Update("UPDATE sk.utilisateur SET role=#{role},actif=#{actif},updated_at=NOW() " +
            "WHERE id=#{id typeHandler=\"com.gestion.sharedkernel.application.handlers.UUIDTypeHandler\"}")
    void update(UtilisateurEntity e);

    @Update("UPDATE sk.utilisateur SET derniere_connexion=NOW() " +
            "WHERE id=#{id typeHandler=\"com.gestion.sharedkernel.application.handlers.UUIDTypeHandler\"}")
    void updateConnexion(UUID id);
}

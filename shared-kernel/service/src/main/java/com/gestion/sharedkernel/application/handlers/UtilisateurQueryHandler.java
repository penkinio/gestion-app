package com.gestion.sharedkernel.application.handlers;

import com.gestion.sharedkernel.infrastructure.persistence.entity.UtilisateurEntity;
import com.gestion.sharedkernel.infrastructure.persistence.mapper.UtilisateurMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;


@Service
@RequiredArgsConstructor
public class UtilisateurQueryHandler {
    private final UtilisateurMapper mapper;

    public Optional<UtilisateurEntity> findById(UUID id) {
        return mapper.findById(id);
    }

    public List<UtilisateurEntity> findAllActifs() {
        return mapper.findAllActifs();
    }

    public Optional<UtilisateurEntity> findByEmail(String email) {
        return mapper.findByEmail(email);
    }
}

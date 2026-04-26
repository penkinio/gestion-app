package com.gestion.catalogue.infrastructure.persistence.repositories;

import com.gestion.catalogue.domain.aggregates.Produit;
import com.gestion.catalogue.domain.valueobjects.Prix;
import com.gestion.catalogue.domain.valueobjects.ProduitId;
import com.gestion.catalogue.domain.valueobjects.Reference;
import com.gestion.catalogue.infrastructure.persistence.entity.ProduitEntity;
import com.gestion.catalogue.infrastructure.persistence.mapper.ProduitMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProduitRepositoryImplTest {

    @Mock
    private ProduitMapper mapper;

    @InjectMocks
    private ProduitRepositoryImpl repository;

    @Test
    void testSauvegarderNouveauProduit() {
        Produit produit = Produit.creer("LP-001", "Laptop", Prix.of(BigDecimal.TEN, BigDecimal.ZERO), UUID.randomUUID(), 1, "U");
        
        repository.sauvegarder(produit);

        verify(mapper).insert(any(ProduitEntity.class));
        verify(mapper, never()).update(any());
    }

    @Test
    void testSauvegarderExistant() {
        Produit produit = Produit.reconstituer(UUID.randomUUID(), "LP-001", "Laptop", Prix.of(BigDecimal.TEN, BigDecimal.ZERO), UUID.randomUUID(), 1, "U", true, 1);
        when(mapper.update(any())).thenReturn(1);

        repository.sauvegarder(produit);

        verify(mapper).update(any(ProduitEntity.class));
        verify(mapper, never()).insert(any());
    }

    @Test
    void testSauvegarderConflitVersion() {
        Produit produit = Produit.reconstituer(UUID.randomUUID(), "LP-001", "Laptop", Prix.of(BigDecimal.TEN, BigDecimal.ZERO), UUID.randomUUID(), 1, "U", true, 1);
        when(mapper.update(any())).thenReturn(0);

        assertThrows(IllegalStateException.class, () -> repository.sauvegarder(produit));
    }

    @Test
    void testTrouverParId() {
        UUID id = UUID.randomUUID();
        ProduitEntity entity = new ProduitEntity();
        entity.setId(id);
        entity.setReference("LP-001");
        entity.setNom("Laptop");
        entity.setPrixVenteHt(BigDecimal.TEN);
        entity.setActif(true);
        entity.setVersion(1);

        when(mapper.findById(id)).thenReturn(Optional.of(entity));

        Optional<Produit> result = repository.trouverParId(new ProduitId(id));

        assertTrue(result.isPresent());
        assertEquals("LP-001", result.get().getReference().valeur());
    }
}

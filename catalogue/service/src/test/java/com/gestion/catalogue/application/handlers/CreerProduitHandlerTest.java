package com.gestion.catalogue.application.handlers;

import com.gestion.catalogue.application.commands.CreerProduitCommand;
import com.gestion.catalogue.domain.aggregates.Produit;
import com.gestion.catalogue.domain.repositories.ProduitRepository;
import com.gestion.catalogue.domain.valueobjects.Reference;
import com.gestion.catalogue.infrastructure.messaging.producer.CatalogueEventProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreerProduitHandlerTest {

    @Mock
    private ProduitRepository produitRepository;

    @Mock
    private CatalogueEventProducer eventProducer;

    @InjectMocks
    private CreerProduitHandler handler;

    private CreerProduitCommand validCommand;

    @BeforeEach
    void setUp() {
        validCommand = new CreerProduitCommand(
                "LP-001",
                "Laptop",
                new BigDecimal("800.00"),
                new BigDecimal("1000.00"),
                UUID.randomUUID(),
                1,
                "UNITE"
        );
    }

    @Test
    void testHandleSuccess() {
        // Arrange
        when(produitRepository.existeParReference(any(Reference.class))).thenReturn(false);
        when(produitRepository.sauvegarder(any(Produit.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        String resultId = handler.handle(validCommand);

        // Assert
        assertNotNull(resultId);
        verify(produitRepository).sauvegarder(any(Produit.class));
        verify(eventProducer).publierDansOutbox(any());
    }

    @Test
    void testHandleReferenceExisteDeja() {
        // Arrange
        when(produitRepository.existeParReference(any(Reference.class))).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> handler.handle(validCommand));
        verify(produitRepository, never()).sauvegarder(any());
    }
}

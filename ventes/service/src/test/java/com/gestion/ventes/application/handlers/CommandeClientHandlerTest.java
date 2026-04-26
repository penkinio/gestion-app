package com.gestion.ventes.application.handlers;

import com.gestion.ventes.application.commands.PasserCommandeCommand;
import com.gestion.ventes.infrastructure.messaging.producer.VentesEventProducer;
import com.gestion.ventes.infrastructure.persistence.entity.CommandeClientEntity;
import com.gestion.ventes.infrastructure.persistence.entity.LigneCommandeEntity;
import com.gestion.ventes.infrastructure.persistence.mapper.CommandeClientMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeClientHandlerTest {

    @Mock
    private CommandeClientMapper commandeMapper;

    @Mock
    private VentesEventProducer eventProducer;

    @InjectMocks
    private CommandeClientHandler handler;

    private UUID clientId;
    private UUID produitId;

    @BeforeEach
    void setUp() {
        clientId = UUID.randomUUID();
        produitId = UUID.randomUUID();
    }

    @Test
    void testPasserCommande() {
        // Arrange
        PasserCommandeCommand.LigneCmd ligne = new PasserCommandeCommand.LigneCmd(
                produitId, "Produit Test", BigDecimal.valueOf(2), BigDecimal.valueOf(100), BigDecimal.valueOf(20), BigDecimal.ZERO);
        PasserCommandeCommand command = new PasserCommandeCommand(clientId, "Adresse Test", List.of(ligne));

        when(commandeMapper.findByStatut("NOUVEAU")).thenReturn(Collections.emptyList());
        when(commandeMapper.findByStatut("EN_COURS")).thenReturn(Collections.emptyList());

        // Act
        String commandeIdStr = handler.passer(command);

        // Assert
        assertNotNull(commandeIdStr);
        verify(commandeMapper).insert(any(CommandeClientEntity.class));
        verify(commandeMapper).insertLigne(any(LigneCommandeEntity.class));
        verify(eventProducer).publierDansOutbox(any());
        
        ArgumentCaptor<CommandeClientEntity> entityCaptor = ArgumentCaptor.forClass(CommandeClientEntity.class);
        verify(commandeMapper).insert(entityCaptor.capture());
        assertEquals("Adresse Test", entityCaptor.getValue().getAdresseLivraison());
        assertEquals("EN_COURS", entityCaptor.getValue().getStatut());
        assertTrue(entityCaptor.getValue().getNumero().startsWith("CC-" + java.time.Year.now()));
    }
}

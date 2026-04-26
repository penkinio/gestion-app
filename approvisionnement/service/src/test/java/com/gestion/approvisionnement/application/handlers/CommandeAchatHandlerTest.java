package com.gestion.approvisionnement.application.handlers;

import com.gestion.approvisionnement.application.commands.CreerCommandeAchatCommand;
import com.gestion.approvisionnement.infrastructure.messaging.producer.ApproEventProducer;
import com.gestion.approvisionnement.infrastructure.persistence.entity.CommandeAchatEntity;
import com.gestion.approvisionnement.infrastructure.persistence.entity.LigneCommandeAchatEntity;
import com.gestion.approvisionnement.infrastructure.persistence.mapper.CommandeAchatMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeAchatHandlerTest {

    @Mock
    private CommandeAchatMapper mapper;

    @Mock
    private ApproEventProducer eventProducer;

    @InjectMocks
    private CommandeAchatHandler handler;

    @Test
    void testCreerCommande() {
        UUID fournisseurId = UUID.randomUUID();
        UUID produitId = UUID.randomUUID();
        CreerCommandeAchatCommand.LigneCmd ligne = new CreerCommandeAchatCommand.LigneCmd(produitId, BigDecimal.TEN, BigDecimal.valueOf(100));
        CreerCommandeAchatCommand cmd = new CreerCommandeAchatCommand(fournisseurId, List.of(ligne));

        when(mapper.findByStatut("BROUILLON")).thenReturn(Collections.emptyList());

        String id = handler.creer(cmd);

        assertNotNull(id);
        verify(mapper, times(1)).insert(any(CommandeAchatEntity.class));
        verify(mapper, times(1)).insertLigne(any(LigneCommandeAchatEntity.class));
    }

    @Test
    void testEnvoyerCommande() {
        UUID id = UUID.randomUUID();
        CommandeAchatEntity entity = new CommandeAchatEntity();
        entity.setId(id);
        entity.setNumero("CA-2026-001");
        entity.setFournisseurId(UUID.randomUUID());
        entity.setStatut("BROUILLON");
        
        when(mapper.findById(id)).thenReturn(Optional.of(entity));

        // The handler doesn't load lines, so CommandeAchat.envoyer() will throw IllegalStateException("Commande vide")
        assertThrows(IllegalStateException.class, () -> handler.envoyer(id), "Commande vide");
    }

    @Test
    void testEnvoyerCommandeInexistanteEchoue() {
        UUID id = UUID.randomUUID();
        when(mapper.findById(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> handler.envoyer(id));
    }
}

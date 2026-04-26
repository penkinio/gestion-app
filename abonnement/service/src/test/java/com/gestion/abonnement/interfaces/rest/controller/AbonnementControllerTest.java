package com.gestion.abonnement.interfaces.rest.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.abonnement.application.commands.SouscrireCommand;
import com.gestion.abonnement.application.handlers.AbonnementHandler;
import com.gestion.abonnement.domain.services.MRRCalculationService;
import com.gestion.abonnement.infrastructure.persistence.entity.AbonnementEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.AbonnementMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AbonnementController.class)
class AbonnementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AbonnementHandler handler;

    @MockBean
    private AbonnementMapper mapper;

    @MockBean
    private MRRCalculationService mrrService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldSouscrire() throws Exception {
        UUID clientId = UUID.randomUUID();
        UUID planId = UUID.randomUUID();
        UUID subscriptionId = UUID.randomUUID();
        SouscrireCommand cmd = new SouscrireCommand(clientId, planId, "MENSUEL", BigDecimal.ZERO, false);

        when(handler.souscrire(any(SouscrireCommand.class))).thenReturn(subscriptionId.toString());

        mockMvc.perform(post("/api/v1/abonnements")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cmd)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/abonnements/" + subscriptionId));

        verify(handler).souscrire(any(SouscrireCommand.class));
    }

    @Test
    void shouldResilier() throws Exception {
        UUID subscriptionId = UUID.randomUUID();
        String motif = "Trop cher";

        mockMvc.perform(delete("/api/v1/abonnements/{id}", subscriptionId)
                        .param("motif", motif))
                .andExpect(status().isOk());

        verify(handler).resilier(eq(subscriptionId), eq(motif));
    }

    @Test
    void shouldGetByClient() throws Exception {
        UUID clientId = UUID.randomUUID();
        AbonnementEntity entity = new AbonnementEntity();
        entity.setId(UUID.randomUUID());
        entity.setClientId(clientId);

        when(mapper.findByClient(clientId)).thenReturn(List.of(entity));

        mockMvc.perform(get("/api/v1/abonnements/client/{clientId}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(entity.getId().toString()));

        verify(mapper).findByClient(clientId);
    }

    @Test
    void shouldGetActifs() throws Exception {
        AbonnementEntity entity = new AbonnementEntity();
        entity.setId(UUID.randomUUID());
        entity.setStatut("ACTIF");

        when(mapper.findByStatut("ACTIF")).thenReturn(List.of(entity));

        mockMvc.perform(get("/api/v1/abonnements/actifs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].statut").value("ACTIF"));

        verify(mapper).findByStatut("ACTIF");
    }

    @Test
    void shouldGetMRR() throws Exception {
        BigDecimal mrr = new BigDecimal("1000.00");
        when(mrrService.calculerMRRGlobal()).thenReturn(mrr);

        mockMvc.perform(get("/api/v1/abonnements/mrr"))
                .andExpect(status().isOk())
                .andExpect(content().string(mrr.toString()));

        verify(mrrService).calculerMRRGlobal();
    }
}

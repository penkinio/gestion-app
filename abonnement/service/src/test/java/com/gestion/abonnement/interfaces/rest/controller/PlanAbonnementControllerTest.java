package com.gestion.abonnement.interfaces.rest.controller;

import com.gestion.abonnement.infrastructure.persistence.entity.PlanAbonnementEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.PlanAbonnementMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PlanAbonnementController.class)
class PlanAbonnementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PlanAbonnementMapper mapper;

    @Test
    void shouldGetAll() throws Exception {
        PlanAbonnementEntity plan = new PlanAbonnementEntity();
        plan.setId(UUID.randomUUID());
        plan.setNom("Plan Test");

        when(mapper.findAll()).thenReturn(List.of(plan));

        mockMvc.perform(get("/api/v1/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(plan.getId().toString()))
                .andExpect(jsonPath("$[0].nom").value("Plan Test"));

        verify(mapper).findAll();
    }

    @Test
    void shouldGetById() throws Exception {
        UUID id = UUID.randomUUID();
        PlanAbonnementEntity plan = new PlanAbonnementEntity();
        plan.setId(id);
        plan.setNom("Plan Test");

        when(mapper.findById(id)).thenReturn(Optional.of(plan));

        mockMvc.perform(get("/api/v1/plans/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.nom").value("Plan Test"));

        verify(mapper).findById(id);
    }

    @Test
    void shouldReturnNotFoundWhenPlanDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        when(mapper.findById(id)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/plans/{id}", id))
                .andExpect(status().isNotFound());

        verify(mapper).findById(id);
    }
}

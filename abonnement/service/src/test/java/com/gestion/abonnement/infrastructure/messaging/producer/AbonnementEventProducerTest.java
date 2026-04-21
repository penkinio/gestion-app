package com.gestion.abonnement.infrastructure.messaging.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.abonnement.domain.events.DomainEvent;
import com.gestion.abonnement.infrastructure.persistence.entity.OutboxEventEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.OutboxEventMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbonnementEventProducerTest {

    @Mock
    private OutboxEventMapper outboxMapper;

    @Mock
    private KafkaTemplate<String, String> kafka;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private AbonnementEventProducer producer;

    @Test
    void shouldPublierDansOutbox() throws Exception {
        DomainEvent event = new DomainEvent() {
            @Override
            public String eventType() { return "test.event"; }
            @Override
            public Instant occurredAt() { return Instant.now(); }
        };
        String payload = "{\"test\":\"data\"}";
        when(objectMapper.writeValueAsString(event)).thenReturn(payload);

        producer.publierDansOutbox(event);

        ArgumentCaptor<OutboxEventEntity> captor = ArgumentCaptor.forClass(OutboxEventEntity.class);
        verify(outboxMapper).insert(captor.capture());
        OutboxEventEntity entity = captor.getValue();

        assertNotNull(entity.getId());
        assertEquals("Abonnement", entity.getAggregateType());
        assertEquals("test.event", entity.getEventType());
        assertEquals(payload, entity.getPayload());
    }

    @Test
    void shouldRelayerVersKafka() {
        OutboxEventEntity entity = new OutboxEventEntity();
        entity.setId(UUID.randomUUID());
        entity.setEventType("abonnement.souscrit");
        entity.setPayload("{\"id\":\"123\"}");

        CompletableFuture<org.springframework.kafka.support.SendResult<String, String>> future = new CompletableFuture<>();
        when(kafka.send(any(String.class), any(String.class), any(String.class))).thenReturn(future);

        producer.relayerVersKafka(entity);

        verify(kafka).send(eq("abonnement-souscrit"), eq(entity.getId().toString()), eq(entity.getPayload()));

        // Simulate success
        future.complete(null);
        verify(outboxMapper).markAsPublished(entity.getId());
    }

    @Test
    void shouldNotMarkAsPublishedWhenKafkaFails() {
        OutboxEventEntity entity = new OutboxEventEntity();
        entity.setId(UUID.randomUUID());
        entity.setEventType("abonnement.souscrit");
        entity.setPayload("{\"id\":\"123\"}");

        CompletableFuture<org.springframework.kafka.support.SendResult<String, String>> future = new CompletableFuture<>();
        when(kafka.send(any(String.class), any(String.class), any(String.class))).thenReturn(future);

        producer.relayerVersKafka(entity);

        // Simulate failure
        future.completeExceptionally(new RuntimeException("Kafka error"));
        verify(outboxMapper, never()).markAsPublished(any());
    }
}

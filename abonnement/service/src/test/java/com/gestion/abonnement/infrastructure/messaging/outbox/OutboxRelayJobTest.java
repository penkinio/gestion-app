package com.gestion.abonnement.infrastructure.messaging.outbox;

import com.gestion.abonnement.infrastructure.messaging.producer.AbonnementEventProducer;
import com.gestion.abonnement.infrastructure.persistence.entity.OutboxEventEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.OutboxEventMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OutboxRelayJobTest {

    @Mock
    private OutboxEventMapper mapper;

    @Mock
    private AbonnementEventProducer producer;

    @InjectMocks
    private OutboxRelayJob relayJob;

    @Test
    void shouldRelayUnpublishedEvents() {
        OutboxEventEntity event1 = new OutboxEventEntity();
        event1.setId(UUID.randomUUID());
        OutboxEventEntity event2 = new OutboxEventEntity();
        event2.setId(UUID.randomUUID());
        when(mapper.findUnpublished()).thenReturn(List.of(event1, event2));

        relayJob.relay();

        verify(mapper).findUnpublished();
        verify(producer).relayerVersKafka(event1);
        verify(producer).relayerVersKafka(event2);
    }

    @Test
    void shouldDoNothingWhenNoUnpublishedEvents() {
        when(mapper.findUnpublished()).thenReturn(List.of());

        relayJob.relay();

        verify(mapper).findUnpublished();
        verify(producer, never()).relayerVersKafka(any());
    }
}

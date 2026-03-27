package com.gestion.abonnement.infrastructure.messaging.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.abonnement.domain.events.DomainEvent;
import com.gestion.abonnement.infrastructure.persistence.entity.OutboxEventEntity;
import com.gestion.abonnement.infrastructure.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;


@Component
@RequiredArgsConstructor
@Slf4j
public class AbonnementEventProducer {
    private final OutboxEventMapper outboxMapper;
    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;

    public void publierDansOutbox(DomainEvent event) {
        try {
            var e = new OutboxEventEntity();
            e.setId(UUID.randomUUID());
            e.setAggregateType("Abonnement");
            e.setEventType(event.eventType());
            e.setPayload(objectMapper.writeValueAsString(event));
            outboxMapper.insert(e);
        } catch (Exception ex) {
            throw new RuntimeException("Echec outbox", ex);
        }
    }

    public void relayerVersKafka(OutboxEventEntity event) {
        kafka.send(event.getEventType().replace(".", "-"), event.getId().toString(), event.getPayload())
                .whenComplete((r, ex) -> {
                    if (ex == null) outboxMapper.markAsPublished(event.getId());
                });
    }
}

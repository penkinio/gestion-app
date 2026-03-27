package com.gestion.catalogue.infrastructure.messaging.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gestion.catalogue.domain.events.DomainEvent;
import com.gestion.catalogue.infrastructure.persistence.entity.OutboxEventEntity;
import com.gestion.catalogue.infrastructure.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CatalogueEventProducer {

    private final OutboxEventMapper outboxMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    // Étape 1 : persister dans outbox (même transaction que l'aggregate)
    public void publierDansOutbox(DomainEvent event) {
        try {
            var entity = new OutboxEventEntity();
            entity.setId(UUID.randomUUID());
            entity.setAggregateType("Produit");
            entity.setEventType(event.eventType());
            entity.setPayload(objectMapper.writeValueAsString(event));
            outboxMapper.insert(entity);
        } catch (Exception e) {
            throw new RuntimeException("Echec serialisation event outbox", e);
        }
    }

    // Étape 2 : relay job publie vers Kafka (hors transaction métier)
    public void relayerVersKafka(OutboxEventEntity event) {
        var topic = event.getEventType().replace(".", "-");
        kafkaTemplate.send(topic, event.getAggregateId().toString(), event.getPayload())
                .whenComplete((result, ex) -> {
                    if (ex == null) {
                        outboxMapper.markAsPublished(event.getId());
                        log.debug("Event publie: {} -> {}", event.getEventType(), topic);
                    } else {
                        log.error("Echec publication event: {}", event.getId(), ex);
                    }
                });
    }
}

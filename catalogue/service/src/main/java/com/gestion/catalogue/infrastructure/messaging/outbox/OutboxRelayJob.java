package com.gestion.catalogue.infrastructure.messaging.outbox;

import com.gestion.catalogue.infrastructure.messaging.producer.CatalogueEventProducer;
import com.gestion.catalogue.infrastructure.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxRelayJob {

    private final OutboxEventMapper outboxMapper;
    private final CatalogueEventProducer eventProducer;

    @Scheduled(fixedDelay = 1000)  // toutes les secondes
    public void relay() {
        var pending = outboxMapper.findUnpublished();
        if (!pending.isEmpty()) {
            log.debug("Outbox relay: {} events en attente", pending.size());
            pending.forEach(eventProducer::relayerVersKafka);
        }
    }
}

package com.gestion.inventaire.infrastructure.messaging.outbox;

import com.gestion.inventaire.infrastructure.messaging.producer.InventaireEventProducer;
import com.gestion.inventaire.infrastructure.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxRelayJob {
    private final OutboxEventMapper mapper;
    private final InventaireEventProducer producer;

    @Scheduled(fixedDelay = 1000)
    public void relay() {
        mapper.findUnpublished().forEach(producer::relayerVersKafka);
    }
}

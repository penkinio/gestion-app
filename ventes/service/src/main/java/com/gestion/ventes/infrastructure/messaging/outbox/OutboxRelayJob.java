package com.gestion.ventes.infrastructure.messaging.outbox;

import com.gestion.ventes.infrastructure.messaging.producer.VentesEventProducer;
import com.gestion.ventes.infrastructure.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxRelayJob {
    private final OutboxEventMapper mapper;
    private final VentesEventProducer producer;

    @Scheduled(fixedDelay = 1000)
    public void relay() {
        mapper.findUnpublished().forEach(producer::relayerVersKafka);
    }
}

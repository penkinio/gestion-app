package com.gestion.approvisionnement.infrastructure.messaging.outbox;

import com.gestion.approvisionnement.infrastructure.messaging.producer.ApproEventProducer;
import com.gestion.approvisionnement.infrastructure.persistence.mapper.OutboxEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxRelayJob {
    private final OutboxEventMapper mapper;
    private final ApproEventProducer producer;

    @Scheduled(fixedDelay = 1000)
    public void relay() {
        mapper.findUnpublished().forEach(producer::relayerVersKafka);
    }
}

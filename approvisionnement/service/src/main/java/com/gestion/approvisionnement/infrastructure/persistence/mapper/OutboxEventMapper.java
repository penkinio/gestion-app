package com.gestion.approvisionnement.infrastructure.persistence.mapper;

import com.gestion.approvisionnement.infrastructure.persistence.entity.OutboxEventEntity;
import org.apache.ibatis.annotations.*;

import java.util.*;


@Mapper
public interface OutboxEventMapper {
    @Insert("INSERT INTO appro.outbox_event(id,aggregate_type,aggregate_id,event_type,payload) " +
            "VALUES(#{id typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler},#{aggregateType}," +
            "#{aggregateId typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler}," +
            "#{eventType},#{payload}::jsonb)")
    void insert(OutboxEventEntity e);

    @Select("SELECT * FROM appro.outbox_event WHERE published=false ORDER BY created_at LIMIT 100")
    List<OutboxEventEntity> findUnpublished();

    @Update("UPDATE appro.outbox_event SET published=true,published_at=NOW() " +
            "WHERE id=#{id typeHandler=com.gestion.abonnement.application.handlers.UUIDTypeHandler}")
    void markAsPublished(UUID id);
}

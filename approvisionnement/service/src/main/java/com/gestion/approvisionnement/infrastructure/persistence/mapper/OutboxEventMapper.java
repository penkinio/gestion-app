package com.gestion.approvisionnement.infrastructure.persistence.mapper;
import com.gestion.approvisionnement.infrastructure.persistence.entity.OutboxEventEntity;
import org.apache.ibatis.annotations.*;
import java.util.*;


@Mapper
public interface OutboxEventMapper {
    @Insert("INSERT INTO appro.outbox_event(id,aggregate_type,aggregate_id,event_type,payload) VALUES(#{id},#{aggregateType},#{aggregateId},#{eventType},#{payload}::jsonb)")
    void insert(OutboxEventEntity e);
    @Select("SELECT * FROM appro.outbox_event WHERE published=false ORDER BY created_at LIMIT 100")
    List<OutboxEventEntity> findUnpublished();
    @Update("UPDATE appro.outbox_event SET published=true,published_at=NOW() WHERE id=#{id}")
    void markAsPublished(UUID id);
}

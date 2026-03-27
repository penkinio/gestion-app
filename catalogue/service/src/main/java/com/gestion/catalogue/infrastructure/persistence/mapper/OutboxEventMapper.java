package com.gestion.catalogue.infrastructure.persistence.mapper;

import com.gestion.catalogue.infrastructure.persistence.entity.OutboxEventEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.UUID;

@Mapper
public interface OutboxEventMapper {

    @Insert("""
            INSERT INTO cat.outbox_event (id, aggregate_type, aggregate_id, event_type, payload)
            VALUES (#{id typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"}, #{aggregateType}, 
                    #{aggregateId typeHandler="com.gestion.catalogue.application.handlers.UUIDTypeHandler"}, #{eventType}, 
                    #{payload}::jsonb)
            """)
    void insert(OutboxEventEntity event);

    @Select("SELECT * FROM cat.outbox_event WHERE published = false ORDER BY created_at LIMIT 100")
    List<OutboxEventEntity> findUnpublished();

    @Update("UPDATE cat.outbox_event SET published = true, published_at = NOW() " +
            "WHERE id = #{id typeHandler=\"com.gestion.catalogue.application.handlers.UUIDTypeHandler\"}")
    void markAsPublished(UUID id);
}

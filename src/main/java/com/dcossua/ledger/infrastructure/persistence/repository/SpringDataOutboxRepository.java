package com.dcossua.ledger.infrastructure.persistence.repository;

import com.dcossua.ledger.domain.event.enums.AggregateType;
import com.dcossua.ledger.infrastructure.persistence.entity.OutboxEventEntity;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataOutboxRepository extends JpaRepository<OutboxEventEntity, UUID> {

    List<OutboxEventEntity> findByAggregateTypeAndAggregateId(AggregateType aggregateType,
                                                              String aggregateId);
}
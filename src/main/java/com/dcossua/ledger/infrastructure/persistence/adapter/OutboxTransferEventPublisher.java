package com.dcossua.ledger.infrastructure.persistence.adapter;

import com.dcossua.ledger.application.port.TransferEventPublisher;
import com.dcossua.ledger.domain.event.enums.EventType;
import com.dcossua.ledger.domain.event.TransferCompletedEvent;
import com.dcossua.ledger.infrastructure.persistence.entity.OutboxEventEntity;
import com.dcossua.ledger.infrastructure.persistence.repository.SpringDataOutboxRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Component
public class OutboxTransferEventPublisher implements TransferEventPublisher {

    private final SpringDataOutboxRepository outboxRepository;
    private final JsonMapper jsonMapper;

    public OutboxTransferEventPublisher(SpringDataOutboxRepository outboxRepository,
                                        JsonMapper jsonMapper) {
        this.outboxRepository = outboxRepository;
        this.jsonMapper = jsonMapper;
    }

    // MANDATORY: fails if there is no transaction, so the event can only be
    // stored together with the change that produced it
    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publish(TransferCompletedEvent event) {
        OutboxEventEntity outboxEvent = new OutboxEventEntity(
                event.eventId(),
                EventType.TRANSFER_COMPLETED,
                String.valueOf(event.transferId()),
                jsonMapper.writeValueAsString(event),
                event.occurredAt());
        outboxRepository.save(outboxEvent);
    }
}
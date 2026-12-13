package com.dcossua.ledger.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.domain.event.enums.AggregateType;
import com.dcossua.ledger.domain.event.enums.EventType;
import com.dcossua.ledger.domain.exception.InsufficientFundsException;
import com.dcossua.ledger.infrastructure.persistence.entity.OutboxEventEntity;
import com.dcossua.ledger.infrastructure.persistence.repository.SpringDataOutboxRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

class OutboxIntegrationTest extends IntegrationTestBase {

    @Autowired
    private SpringDataOutboxRepository outboxRepository;

    @Test
    void aCompletedTransferStoresOneEventInTheOutbox() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");

        Transfer transfer = transferService.transfer(ana, luis, new BigDecimal("25.50"), "EUR",
                newKey());

        List<OutboxEventEntity> events = outboxEventsOf(transfer);
        assertThat(events).hasSize(1);
        OutboxEventEntity event = events.get(0);
        assertThat(event.getEventType()).isEqualTo(EventType.TRANSFER_COMPLETED);
        assertThat(event.getAggregateType()).isEqualTo(AggregateType.TRANSFER);
        assertThat(event.getPublishedAt()).isNull();
        assertThat(event.getPayload())
                .contains("\"transferId\":" + transfer.id())
                .contains("\"amount\":\"25.50\"")
                .contains("\"currency\":\"EUR\"");
    }

    @Test
    void aRetriedTransferDoesNotStoreTheEventTwice() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");
        String key = newKey();

        Transfer transfer = transferService.transfer(ana, luis, new BigDecimal("10"), "EUR", key);
        transferService.transfer(ana, luis, new BigDecimal("10"), "EUR", key);

        assertThat(outboxEventsOf(transfer)).hasSize(1);
    }

    @Test
    void aFailedTransferStoresNoEvent() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");
        long eventsBefore = outboxRepository.count();

        assertThatThrownBy(() ->
                transferService.transfer(ana, luis, new BigDecimal("1000"), "EUR", newKey()))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(outboxRepository.count()).isEqualTo(eventsBefore);
    }

    private List<OutboxEventEntity> outboxEventsOf(Transfer transfer) {
        return outboxRepository.findByAggregateTypeAndAggregateId(
                AggregateType.TRANSFER, String.valueOf(transfer.id()));
    }
}
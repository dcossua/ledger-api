package com.dcossua.ledger.domain.event;

import static org.assertj.core.api.Assertions.assertThat;

import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.domain.Transfer;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class TransferCompletedEventTest {

    @Test
    void copiesTheTransferData() {
        Transfer transfer = new Transfer(7L, 1L, 2L, Money.of("25.5", "EUR"), "key-1",
                Instant.now());

        TransferCompletedEvent event = TransferCompletedEvent.from(transfer);

        assertThat(event.transferId()).isEqualTo(7L);
        assertThat(event.fromAccountId()).isEqualTo(1L);
        assertThat(event.toAccountId()).isEqualTo(2L);
        assertThat(event.amount()).isEqualTo("25.50");
        assertThat(event.currency()).isEqualTo("EUR");
    }

    @Test
    void everyEventGetsItsOwnId() {
        Transfer transfer = new Transfer(7L, 1L, 2L, Money.of("10", "EUR"), "key-1",
                Instant.now());

        TransferCompletedEvent first = TransferCompletedEvent.from(transfer);
        TransferCompletedEvent second = TransferCompletedEvent.from(transfer);

        assertThat(first.eventId()).isNotNull();
        assertThat(first.eventId()).isNotEqualTo(second.eventId());
    }
}
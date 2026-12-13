package com.dcossua.ledger.domain.event;

import com.dcossua.ledger.domain.Transfer;
import java.time.Instant;
import java.util.UUID;

public record TransferCompletedEvent(
        UUID eventId,
        Long transferId,
        Long fromAccountId,
        Long toAccountId,
        String amount,
        String currency,
        Instant occurredAt) {

    public static TransferCompletedEvent from(Transfer transfer) {
        return new TransferCompletedEvent(
                UUID.randomUUID(),
                transfer.id(),
                transfer.fromAccountId(),
                transfer.toAccountId(),
                transfer.amount().amount().toPlainString(),
                transfer.amount().currency().getCurrencyCode(),
                Instant.now());
    }
}
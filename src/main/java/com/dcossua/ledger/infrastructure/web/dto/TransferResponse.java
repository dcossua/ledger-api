package com.dcossua.ledger.infrastructure.web.dto;

import com.dcossua.ledger.domain.Transfer;
import java.time.Instant;

public record TransferResponse(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        String amount,
        String currency,
        Instant createdAt) {

    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.id(),
                transfer.fromAccountId(),
                transfer.toAccountId(),
                transfer.amount().amount().toPlainString(),
                transfer.amount().currency().getCurrencyCode(),
                transfer.createdAt());
    }
}
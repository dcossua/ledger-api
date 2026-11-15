package com.dcossua.ledger.domain;

import java.time.Instant;
import java.util.Objects;

import com.dcossua.ledger.domain.exception.InvalidTransferException;

public record Transfer(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        Money amount,
        String idempotencyKey,
        Instant createdAt) {

    public Transfer {
        Objects.requireNonNull(fromAccountId, "fromAccountId is required");
        Objects.requireNonNull(toAccountId, "toAccountId is required");
        Objects.requireNonNull(amount, "amount is required");
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new InvalidTransferException("Idempotency key is required");
        }
        if (fromAccountId.equals(toAccountId)) {
            throw new InvalidTransferException("Cannot transfer to the same account");
        }
        if (!amount.isPositive()) {
            throw new InvalidTransferException("Amount must be greater than zero");
        }
    }

    public static Transfer create(Long fromAccountId, Long toAccountId, Money amount, String idempotencyKey) {
        return new Transfer(null, fromAccountId, toAccountId, amount, idempotencyKey, Instant.now());
    }
}
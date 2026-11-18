package com.dcossua.ledger.infrastructure.web.dto;

import com.dcossua.ledger.domain.Account;
import java.time.Instant;

public record AccountResponse(
        Long id,
        String ownerName,
        String balance,
        String currency,
        Instant createdAt) {

    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getOwnerName(),
                account.getBalance().amount().toPlainString(),
                account.getCurrency().getCurrencyCode(),
                account.getCreatedAt());
    }
}
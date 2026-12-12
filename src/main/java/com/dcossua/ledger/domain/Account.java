package com.dcossua.ledger.domain;

import java.time.Instant;
import java.util.Currency;
import java.util.Objects;

import com.dcossua.ledger.domain.exception.DomainException;
import com.dcossua.ledger.domain.exception.InsufficientFundsException;

public class Account {

    private final Long id;
    private final String ownerName;
    private Money balance;
    private final long version;
    private final Instant createdAt;

    public Account(Long id, String ownerName, Money balance, long version, Instant createdAt) {
        this.id = id;
        this.ownerName = Objects.requireNonNull(ownerName, "ownerName is required");
        this.balance = Objects.requireNonNull(balance, "balance is required");
        this.version = version;
        this.createdAt = createdAt;
    }

    public static Account open(String ownerName, Currency currency) {
        if (ownerName == null || ownerName.isBlank()) {
            throw new DomainException("Owner name is required");
        }
        return new Account(null, ownerName.trim(), Money.zero(currency), 0, Instant.now());
    }

    public void deposit(Money amount) {
        requirePositive(amount);
        balance = balance.add(amount);
    }

    public void withdraw(Money amount) {
        requirePositive(amount);
        Money newBalance = balance.subtract(amount);
        if (newBalance.isNegative()) {
            throw new InsufficientFundsException(id);
        }
        balance = newBalance;
    }

    private void requirePositive(Money amount) {
        if (!amount.isPositive()) {
            throw new DomainException("Amount must be greater than zero");
        }
    }

    public Long getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public Money getBalance() { return balance; }
    public Currency getCurrency() { return balance.currency(); }
    public long getVersion() { return version; }
    public Instant getCreatedAt() { return createdAt; }
}
package com.dcossua.ledger.domain.exception;

public class AccountNotFoundException extends DomainException {

    public AccountNotFoundException(Long accountId) {
        super("Account " + accountId + " not found");
    }
}
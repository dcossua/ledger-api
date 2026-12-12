package com.dcossua.ledger.domain.exception;

public class InsufficientFundsException extends DomainException {

    public InsufficientFundsException(Long accountId) {
        super("Account " + accountId + " does not have enough funds");
    }
}

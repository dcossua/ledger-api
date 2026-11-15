package com.dcossua.ledger.domain.exception;

import java.util.Currency;

public class CurrencyMismatchException  extends DomainException {

    public CurrencyMismatchException(Currency expected, Currency actual) {
        super("Expected currency " + expected + " but got " + actual);
    }
}

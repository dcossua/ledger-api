package com.dcossua.ledger.application;

import com.dcossua.ledger.domain.exception.DomainException;
import java.util.Currency;
import java.util.Locale;

public final class Currencies {

    private Currencies() {
    }

    public static Currency of(String currencyCode) {
        if (currencyCode == null || currencyCode.isBlank()) {
            throw new DomainException("Currency is required");
        }
        try {
            return Currency.getInstance(currencyCode.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new DomainException("Unsupported currency: " + currencyCode);
        }
    }
}
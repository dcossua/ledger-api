package com.dcossua.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dcossua.ledger.domain.exception.CurrencyMismatchException;
import com.dcossua.ledger.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void alwaysStoresTwoDecimals() {
        Money money = Money.of("10", "EUR");

        assertThat(money.amount().toPlainString()).isEqualTo("10.00");
    }

    @Test
    void sameAmountWithDifferentDecimalsIsEqual() {
        assertThat(Money.of("5", "EUR")).isEqualTo(Money.of("5.00", "EUR"));
    }

    @Test
    void rejectsMoreThanTwoDecimals() {
        assertThatThrownBy(() -> Money.of("1.005", "EUR"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("2 decimals");
    }

    @Test
    void addsAmountsInTheSameCurrency() {
        Money result = Money.of("10.50", "EUR").add(Money.of("2.25", "EUR"));

        assertThat(result).isEqualTo(Money.of("12.75", "EUR"));
    }

    @Test
    void rejectsOperationsWithDifferentCurrencies() {
        assertThatThrownBy(() -> Money.of("10", "EUR").add(Money.of("10", "USD")))
                .isInstanceOf(CurrencyMismatchException.class);
    }
}
package com.dcossua.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dcossua.ledger.domain.exception.CurrencyMismatchException;
import com.dcossua.ledger.domain.exception.DomainException;
import com.dcossua.ledger.domain.exception.InsufficientFundsException;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class AccountTest {

    private static final Currency EUR = Currency.getInstance("EUR");

    @Test
    void newAccountStartsWithZeroBalance() {
        Account account = Account.open("Ana", EUR);

        assertThat(account.getBalance()).isEqualTo(Money.zero(EUR));
        assertThat(account.getId()).isNull();
    }

    @Test
    void trimsTheOwnerName() {
        Account account = Account.open("  Ana  ", EUR);

        assertThat(account.getOwnerName()).isEqualTo("Ana");
    }

    @Test
    void rejectsBlankOwnerName() {
        assertThatThrownBy(() -> Account.open("   ", EUR))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void depositIncreasesTheBalance() {
        Account account = Account.open("Ana", EUR);

        account.deposit(Money.of("100", "EUR"));

        assertThat(account.getBalance()).isEqualTo(Money.of("100", "EUR"));
    }

    @Test
    void withdrawDecreasesTheBalance() {
        Account account = Account.open("Ana", EUR);
        account.deposit(Money.of("100", "EUR"));

        account.withdraw(Money.of("25.50", "EUR"));

        assertThat(account.getBalance()).isEqualTo(Money.of("74.50", "EUR"));
    }

    @Test
    void cannotWithdrawMoreThanTheBalance() {
        Account account = Account.open("Ana", EUR);
        account.deposit(Money.of("10", "EUR"));

        assertThatThrownBy(() -> account.withdraw(Money.of("10.01", "EUR")))
                .isInstanceOf(InsufficientFundsException.class);
        assertThat(account.getBalance()).isEqualTo(Money.of("10", "EUR"));
    }

    @Test
    void rejectsZeroAmounts() {
        Account account = Account.open("Ana", EUR);

        assertThatThrownBy(() -> account.deposit(Money.of("0", "EUR")))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void rejectsDepositsInAnotherCurrency() {
        Account account = Account.open("Ana", EUR);

        assertThatThrownBy(() -> account.deposit(Money.of("10", "USD")))
                .isInstanceOf(CurrencyMismatchException.class);
    }
}
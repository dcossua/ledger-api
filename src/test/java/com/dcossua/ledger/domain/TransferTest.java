package com.dcossua.ledger.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dcossua.ledger.domain.exception.InvalidTransferException;
import org.junit.jupiter.api.Test;

class TransferTest {

    @Test
    void createsAValidTransfer() {
        Transfer transfer = Transfer.create(1L, 2L, Money.of("25.50", "EUR"), "key-1");

        assertThat(transfer.id()).isNull();
        assertThat(transfer.createdAt()).isNotNull();
        assertThat(transfer.amount()).isEqualTo(Money.of("25.50", "EUR"));
    }

    @Test
    void cannotTransferToTheSameAccount() {
        assertThatThrownBy(() -> Transfer.create(1L, 1L, Money.of("10", "EUR"), "key-1"))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("same account");
    }

    @Test
    void rejectsZeroAmount() {
        assertThatThrownBy(() -> Transfer.create(1L, 2L, Money.of("0", "EUR"), "key-1"))
                .isInstanceOf(InvalidTransferException.class);
    }

    @Test
    void requiresAnIdempotencyKey() {
        assertThatThrownBy(() -> Transfer.create(1L, 2L, Money.of("10", "EUR"), " "))
                .isInstanceOf(InvalidTransferException.class);
    }
}
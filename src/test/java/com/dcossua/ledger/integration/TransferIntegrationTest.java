package com.dcossua.ledger.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.domain.exception.InsufficientFundsException;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TransferIntegrationTest extends IntegrationTestBase {

    @Test
    void transfersMoneyAndRecordsTheHistory() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");

        transferService.transfer(ana, luis, new BigDecimal("25.50"), "EUR", newKey());

        assertThat(balanceOf(ana)).isEqualByComparingTo("74.50");
        assertThat(balanceOf(luis)).isEqualByComparingTo("25.50");
        assertThat(transactionsOf(ana)).isEqualTo(1L);
        assertThat(transactionsOf(luis)).isEqualTo(1L);
    }

    @Test
    void aRepeatedKeyMovesTheMoneyOnlyOnce() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");
        String key = newKey();

        Transfer first = transferService.transfer(ana, luis, new BigDecimal("25.50"), "EUR", key);
        Transfer retry = transferService.transfer(ana, luis, new BigDecimal("25.50"), "EUR", key);

        assertThat(retry.id()).isEqualTo(first.id());
        assertThat(balanceOf(ana)).isEqualByComparingTo("74.50");
        assertThat(transactionsOf(ana)).isEqualTo(1L);
    }

    @Test
    void aFailedTransferChangesNothing() {
        Long ana = openAccountWith("100");
        Long luis = openAccountWith("0");

        assertThatThrownBy(() ->
                transferService.transfer(ana, luis, new BigDecimal("1000"), "EUR", newKey()))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(balanceOf(ana)).isEqualByComparingTo("100");
        assertThat(balanceOf(luis)).isEqualByComparingTo("0");
        assertThat(transactionsOf(ana)).isEqualTo(0L);
    }
}
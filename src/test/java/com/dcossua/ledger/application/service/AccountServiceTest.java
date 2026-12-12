package com.dcossua.ledger.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dcossua.ledger.application.PagedResult;
import com.dcossua.ledger.application.port.AccountRepository;
import com.dcossua.ledger.application.port.TransferRepository;
import com.dcossua.ledger.domain.Account;
import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.domain.exception.AccountNotFoundException;
import com.dcossua.ledger.domain.exception.DomainException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransferRepository transferRepository;

    @InjectMocks
    private AccountService accountService;

    @Test
    void opensAnAccountWithZeroBalance() {
        when(accountRepository.save(any(Account.class))).thenAnswer(call -> call.getArgument(0));

        Account account = accountService.openAccount("Ana", "eur");

        assertThat(account.getOwnerName()).isEqualTo("Ana");
        assertThat(account.getBalance()).isEqualTo(Money.of("0", "EUR"));
    }

    @Test
    void rejectsAnUnknownCurrency() {
        assertThatThrownBy(() -> accountService.openAccount("Ana", "ZZZ"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Unsupported currency");

        verifyNoInteractions(accountRepository);
    }

    @Test
    void depositsIntoAnExistingAccount() {
        Account ana = account(1L, "Ana", "10");
        when(accountRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(accountRepository.save(ana)).thenReturn(ana);

        Account result = accountService.deposit(1L, new BigDecimal("5.25"), "EUR");

        assertThat(result.getBalance()).isEqualTo(Money.of("15.25", "EUR"));
        verify(accountRepository).save(ana);
    }

    @Test
    void failsWhenTheAccountDoesNotExist() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getAccount(99L))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void checksTheAccountExistsBeforeListingTransactions() {
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.getTransactions(99L, 0, 20))
                .isInstanceOf(AccountNotFoundException.class);

        verifyNoInteractions(transferRepository);
    }

    @Test
    void returnsTheTransactionsOfAnAccount() {
        Transfer transfer = new Transfer(1L, 1L, 2L, Money.of("25.50", "EUR"), "key-1",
                Instant.now());
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account(1L, "Ana", "0")));
        when(transferRepository.findByAccountId(1L, 0, 20))
                .thenReturn(new PagedResult<>(List.of(transfer), 0, 20, 1));

        PagedResult<Transfer> result = accountService.getTransactions(1L, 0, 20);

        assertThat(result.items()).containsExactly(transfer);
        assertThat(result.totalElements()).isEqualTo(1L);
    }

    private static Account account(Long id, String owner, String balance) {
        return new Account(id, owner, Money.of(balance, "EUR"), 0, Instant.now());
    }
}
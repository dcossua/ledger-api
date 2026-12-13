package com.dcossua.ledger.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.dcossua.ledger.application.port.AccountRepository;
import com.dcossua.ledger.application.port.TransferRepository;
import com.dcossua.ledger.domain.Account;
import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.domain.exception.AccountNotFoundException;
import com.dcossua.ledger.domain.exception.InsufficientFundsException;
import com.dcossua.ledger.domain.exception.InvalidTransferException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.dcossua.ledger.application.port.TransferEventPublisher;
import com.dcossua.ledger.domain.event.TransferCompletedEvent;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private TransferEventPublisher eventPublisher;

    @InjectMocks
    private TransferService transferService;

    @Test
    void movesMoneyBetweenAccounts() {
        Account ana = account(1L, "Ana", "100");
        Account luis = account(2L, "Luis", "0");
        when(transferRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(accountRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(luis));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(call -> call.getArgument(0));

        transferService.transfer(1L, 2L, new BigDecimal("25.50"), "EUR", "key-1");

        assertThat(ana.getBalance()).isEqualTo(Money.of("74.50", "EUR"));
        assertThat(luis.getBalance()).isEqualTo(Money.of("25.50", "EUR"));
        verify(accountRepository).save(ana);
        verify(accountRepository).save(luis);

        ArgumentCaptor<Transfer> saved = ArgumentCaptor.forClass(Transfer.class);
        verify(transferRepository).save(saved.capture());
        assertThat(saved.getValue().fromAccountId()).isEqualTo(1L);
        assertThat(saved.getValue().toAccountId()).isEqualTo(2L);
        assertThat(saved.getValue().idempotencyKey()).isEqualTo("key-1");


        ArgumentCaptor<TransferCompletedEvent> event =
                ArgumentCaptor.forClass(TransferCompletedEvent.class);
        verify(eventPublisher).publish(event.capture());
        assertThat(event.getValue().fromAccountId()).isEqualTo(1L);
        assertThat(event.getValue().toAccountId()).isEqualTo(2L);
        assertThat(event.getValue().amount()).isEqualTo("25.50");
    }

    @Test
    void returnsThePreviousTransferWhenTheKeyIsRepeated() {
        Transfer previous = new Transfer(7L, 1L, 2L, Money.of("25.50", "EUR"), "key-1",
                Instant.now());
        when(transferRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.of(previous));

        Transfer result = transferService.transfer(1L, 2L, new BigDecimal("25.50"), "EUR", "key-1");

        assertThat(result).isSameAs(previous);
        verifyNoInteractions(accountRepository, eventPublisher);
        verify(transferRepository, never()).save(any(Transfer.class));
    }

    @Test
    void doesNotSaveAnythingWhenFundsAreInsufficient() {
        Account ana = account(1L, "Ana", "10");
        Account luis = account(2L, "Luis", "0");
        when(transferRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(accountRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(luis));

        assertThatThrownBy(() ->
                transferService.transfer(1L, 2L, new BigDecimal("50"), "EUR", "key-1"))
                .isInstanceOf(InsufficientFundsException.class);

        verify(accountRepository, never()).save(any(Account.class));
        verify(transferRepository, never()).save(any(Transfer.class));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void failsWhenAnAccountDoesNotExist() {
        when(transferRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account(1L, "Ana", "100")));
        when(accountRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                transferService.transfer(1L, 99L, new BigDecimal("10"), "EUR", "key-1"))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void loadsAccountsInAscendingIdOrderToAvoidDeadlocks() {
        Account ana = account(1L, "Ana", "0");
        Account luis = account(2L, "Luis", "50");
        when(transferRepository.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());
        when(accountRepository.findById(1L)).thenReturn(Optional.of(ana));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(luis));
        when(transferRepository.save(any(Transfer.class))).thenAnswer(call -> call.getArgument(0));

        // Luis (id 2) sends money to Ana (id 1), but account 1 must still be loaded first
        transferService.transfer(2L, 1L, new BigDecimal("10"), "EUR", "key-1");

        InOrder order = inOrder(accountRepository);
        order.verify(accountRepository).findById(1L);
        order.verify(accountRepository).findById(2L);
        assertThat(luis.getBalance()).isEqualTo(Money.of("40", "EUR"));
        assertThat(ana.getBalance()).isEqualTo(Money.of("10", "EUR"));
    }

    @Test
    void rejectsAnInvalidTransferBeforeTouchingTheDatabase() {
        assertThatThrownBy(() ->
                transferService.transfer(1L, 1L, new BigDecimal("10"), "EUR", "key-1"))
                .isInstanceOf(InvalidTransferException.class);

        verifyNoInteractions(accountRepository, transferRepository, eventPublisher);
    }

    private static Account account(Long id, String owner, String balance) {
        return new Account(id, owner, Money.of(balance, "EUR"), 0, Instant.now());
    }
}
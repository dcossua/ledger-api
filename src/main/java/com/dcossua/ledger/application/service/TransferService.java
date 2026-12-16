package com.dcossua.ledger.application.service;

import com.dcossua.ledger.application.Currencies;
import com.dcossua.ledger.application.port.AccountRepository;
import com.dcossua.ledger.application.port.TransferEventPublisher;
import com.dcossua.ledger.application.port.TransferRepository;
import com.dcossua.ledger.domain.Account;
import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.domain.event.TransferCompletedEvent;
import com.dcossua.ledger.domain.exception.AccountNotFoundException;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final TransferEventPublisher eventPublisher;

    public TransferService(AccountRepository accountRepository,
                           TransferRepository transferRepository,
                           TransferEventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Transfer transfer(Long fromAccountId, Long toAccountId, BigDecimal amount,
                             String currencyCode, String idempotencyKey) {
        Money money = new Money(amount, Currencies.of(currencyCode));
        Transfer transfer = Transfer.create(fromAccountId, toAccountId, money, idempotencyKey);

        // Same idempotency key = same request retried: return the original result
        Optional<Transfer> previous = transferRepository.findByIdempotencyKey(idempotencyKey);
        if (previous.isPresent()) {
            return previous.get();
        }

        // Load accounts in a fixed order (lowest id first) so that two opposite
        // transfers (A -> B and B -> A) at the same time cannot deadlock
        Account first = findAccount(Math.min(fromAccountId, toAccountId));
        Account second = findAccount(Math.max(fromAccountId, toAccountId));
        Account from = first.getId().equals(fromAccountId) ? first : second;
        Account to = (from == first) ? second : first;

        from.withdraw(money);
        to.deposit(money);

        accountRepository.save(first);
        accountRepository.save(second);
        Transfer saved = transferRepository.save(transfer);

        // Stored in the same transaction as the transfer (transactional outbox)
        eventPublisher.publish(TransferCompletedEvent.from(saved));
        return saved;
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
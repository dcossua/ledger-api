package com.dcossua.ledger.application.service;

import com.dcossua.ledger.application.Currencies;
import com.dcossua.ledger.application.PagedResult;
import com.dcossua.ledger.application.port.AccountRepository;
import com.dcossua.ledger.application.port.TransferRepository;
import com.dcossua.ledger.domain.Account;
import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.domain.exception.AccountNotFoundException;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public AccountService(AccountRepository accountRepository,
                          TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    public Account openAccount(String ownerName, String currencyCode) {
        Account account = Account.open(ownerName, Currencies.of(currencyCode));
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public Account getAccount(Long accountId) {
        return findAccount(accountId);
    }

    public Account deposit(Long accountId, BigDecimal amount, String currencyCode) {
        Account account = findAccount(accountId);
        account.deposit(new Money(amount, Currencies.of(currencyCode)));
        return accountRepository.save(account);
    }

    @Transactional(readOnly = true)
    public PagedResult<Transfer> getTransactions(Long accountId, int page, int size) {
        findAccount(accountId);
        return transferRepository.findByAccountId(accountId, page, size);
    }

    private Account findAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}
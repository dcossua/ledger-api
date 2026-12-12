package com.dcossua.ledger.infrastructure.persistence.adapter;

import com.dcossua.ledger.application.port.AccountRepository;
import com.dcossua.ledger.domain.Account;
import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.infrastructure.persistence.entity.AccountEntity;
import com.dcossua.ledger.infrastructure.persistence.repository.SpringDataAccountRepository;

import java.util.Currency;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class AccountRepositoryAdapter implements AccountRepository {

    private final SpringDataAccountRepository jpaRepository;

    public AccountRepositoryAdapter(SpringDataAccountRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Account save(Account account) {
        AccountEntity saved = jpaRepository.save(toEntity(account));
        return toDomain(saved);
    }

    @Override
    public Optional<Account> findById(Long id) {
        return jpaRepository.findById(id).map(AccountRepositoryAdapter::toDomain);
    }

    private static AccountEntity toEntity(Account account) {
        return new AccountEntity(
                account.getId(),
                account.getOwnerName(),
                account.getCurrency().getCurrencyCode(),
                account.getBalance().amount(),
                account.getVersion(),
                account.getCreatedAt());
    }

    private static Account toDomain(AccountEntity entity) {
        return new Account(
                entity.getId(),
                entity.getOwnerName(),
                new Money(entity.getBalance(), Currency.getInstance(entity.getCurrency())),
                entity.getVersion(),
                entity.getCreatedAt());
    }
}
package com.dcossua.ledger.infrastructure.persistence.adapter;

import com.dcossua.ledger.application.PagedResult;
import com.dcossua.ledger.application.port.TransferRepository;
import com.dcossua.ledger.domain.Money;
import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.infrastructure.persistence.entity.TransferEntity;
import com.dcossua.ledger.infrastructure.persistence.repository.SpringDataTransferRepository;

import java.util.Currency;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
public class TransferRepositoryAdapter implements TransferRepository {

    private final SpringDataTransferRepository jpaRepository;

    public TransferRepositoryAdapter(SpringDataTransferRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Transfer save(Transfer transfer) {
        TransferEntity saved = jpaRepository.save(toEntity(transfer));
        return toDomain(saved);
    }

    @Override
    public Optional<Transfer> findByIdempotencyKey(String idempotencyKey) {
        return jpaRepository.findByIdempotencyKey(idempotencyKey)
                .map(TransferRepositoryAdapter::toDomain);
    }

    @Override
    public PagedResult<Transfer> findByAccountId(Long accountId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size,
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
        Page<Transfer> result = jpaRepository
                .findByFromAccountIdOrToAccountId(accountId, accountId, pageRequest)
                .map(TransferRepositoryAdapter::toDomain);
        return new PagedResult<>(result.getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements());
    }

    private static TransferEntity toEntity(Transfer transfer) {
        return new TransferEntity(
                transfer.id(),
                transfer.fromAccountId(),
                transfer.toAccountId(),
                transfer.amount().amount(),
                transfer.amount().currency().getCurrencyCode(),
                transfer.idempotencyKey(),
                transfer.createdAt());
    }

    private static Transfer toDomain(TransferEntity entity) {
        return new Transfer(
                entity.getId(),
                entity.getFromAccountId(),
                entity.getToAccountId(),
                new Money(entity.getAmount(), Currency.getInstance(entity.getCurrency())),
                entity.getIdempotencyKey(),
                entity.getCreatedAt());
    }
}
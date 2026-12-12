package com.dcossua.ledger.infrastructure.persistence.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.dcossua.ledger.infrastructure.persistence.entity.TransferEntity;

public interface SpringDataTransferRepository extends JpaRepository<TransferEntity, Long> {

    Optional<TransferEntity> findByIdempotencyKey(String idempotencyKey);

    Page<TransferEntity> findByFromAccountIdOrToAccountId(Long fromAccountId, Long toAccountId,
                                                         Pageable pageable);
}
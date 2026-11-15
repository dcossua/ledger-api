package com.dcossua.ledger.infrastructure.persistence.adapter;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dcossua.ledger.infrastructure.persistence.entity.AccountEntity;

public interface SpringDataAccountRepository extends JpaRepository<AccountEntity, Long> {
}
package com.dcossua.ledger.application.port;

import com.dcossua.ledger.application.PagedResult;
import com.dcossua.ledger.domain.Transfer;
import java.util.Optional;

public interface TransferRepository {

    Transfer save(Transfer transfer);

    Optional<Transfer> findByIdempotencyKey(String idempotencyKey);

    PagedResult<Transfer> findByAccountId(Long accountId, int page, int size);
}
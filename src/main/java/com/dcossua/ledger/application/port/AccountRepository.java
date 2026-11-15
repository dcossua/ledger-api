package com.dcossua.ledger.application.port;

import com.dcossua.ledger.domain.Account;
import java.util.Optional;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findById(Long id);
}
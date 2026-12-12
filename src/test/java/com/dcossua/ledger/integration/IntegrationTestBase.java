package com.dcossua.ledger.integration;

import com.dcossua.ledger.TestcontainersConfiguration;
import com.dcossua.ledger.application.service.AccountService;
import com.dcossua.ledger.application.service.TransferService;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
abstract class IntegrationTestBase {

    @Autowired
    protected AccountService accountService;

    @Autowired
    protected TransferService transferService;

    protected Long openAccountWith(String amount) {
        Long id = accountService.openAccount("Test user", "EUR").getId();
        BigDecimal initialBalance = new BigDecimal(amount);
        if (initialBalance.signum() > 0) {
            accountService.deposit(id, initialBalance, "EUR");
        }
        return id;
    }

    protected BigDecimal balanceOf(Long accountId) {
        return accountService.getAccount(accountId).getBalance().amount();
    }

    protected long transactionsOf(Long accountId) {
        return accountService.getTransactions(accountId, 0, 100).totalElements();
    }

    protected static String newKey() {
        return UUID.randomUUID().toString();
    }
}
package com.dcossua.ledger.infrastructure.web.controller;

import com.dcossua.ledger.application.service.AccountService;
import com.dcossua.ledger.domain.Account;
import com.dcossua.ledger.infrastructure.web.dto.AccountResponse;
import com.dcossua.ledger.infrastructure.web.dto.CreateAccountRequest;
import com.dcossua.ledger.infrastructure.web.dto.DepositRequest;
import com.dcossua.ledger.infrastructure.web.dto.PageResponse;
import com.dcossua.ledger.infrastructure.web.dto.TransferResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        Account account = accountService.openAccount(request.ownerName(), request.currency());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(account.getId())
                .toUri();
        return ResponseEntity.created(location).body(AccountResponse.from(account));
    }

    @GetMapping("/{id}")
    public AccountResponse getAccount(@PathVariable Long id) {
        return AccountResponse.from(accountService.getAccount(id));
    }

    @PostMapping("/{id}/deposits")
    public AccountResponse deposit(@PathVariable Long id,
                                   @Valid @RequestBody DepositRequest request) {
        Account account = accountService.deposit(id, request.amount(), request.currency());
        return AccountResponse.from(account);
    }

    @GetMapping("/{id}/transactions")
    public PageResponse<TransferResponse> getTransactions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return PageResponse.from(accountService.getTransactions(id, page, size),
                TransferResponse::from);
    }
}
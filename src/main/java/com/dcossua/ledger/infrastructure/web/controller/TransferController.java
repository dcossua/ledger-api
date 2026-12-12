package com.dcossua.ledger.infrastructure.web.controller;

import com.dcossua.ledger.application.service.TransferService;
import com.dcossua.ledger.domain.Transfer;
import com.dcossua.ledger.infrastructure.web.dto.TransferRequest;
import com.dcossua.ledger.infrastructure.web.dto.TransferResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transfers")
@Tag(name = "Transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse transfer(
            @RequestHeader("Idempotency-Key") @Size(max = 64) String idempotencyKey,
            @Valid @RequestBody TransferRequest request) {
        Transfer transfer = transferService.transfer(
                request.fromAccountId(),
                request.toAccountId(),
                request.amount(),
                request.currency(),
                idempotencyKey);
        return TransferResponse.from(transfer);
    }
}
package com.example.microFin.controllers;

import com.example.microFin.dto.request.AccountCreateRequest;
import com.example.microFin.dto.request.TransactionRequest;
import com.example.microFin.dto.response.Responses.AccountResponse;
import com.example.microFin.dto.response.Responses.TransactionResponse;
import com.example.microFin.entity.Account.AccountStatus;
import com.example.microFin.services.impl.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
@Tag(name = "Account Management")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @PreAuthorize("hasAuthority('ACCOUNT_CREATE')")
    @Operation(summary = "Open a new account")
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ACCOUNT_READ')")
    @Operation(summary = "List all accounts")
    public ResponseEntity<Page<AccountResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(accountService.getAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ACCOUNT_READ')")
    @Operation(summary = "Get account by ID")
    public ResponseEntity<AccountResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getById(id));
    }

    @PostMapping("/{id}/deposit")
    @PreAuthorize("hasAuthority('ACCOUNT_DEPOSIT')")
    @Operation(summary = "Make a deposit")
    public ResponseEntity<TransactionResponse> deposit(@PathVariable Long id,
                                                        @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(accountService.deposit(id, request));
    }

    @PostMapping("/{id}/withdraw")
    @PreAuthorize("hasAuthority('ACCOUNT_WITHDRAW')")
    @Operation(summary = "Make a withdrawal")
    public ResponseEntity<TransactionResponse> withdraw(@PathVariable Long id,
                                                         @Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.ok(accountService.withdraw(id, request));
    }

    @GetMapping("/{id}/transactions")
    @PreAuthorize("hasAuthority('ACCOUNT_READ')")
    @Operation(summary = "Get account transaction history")
    public ResponseEntity<Page<TransactionResponse>> getTransactions(@PathVariable Long id, Pageable pageable) {
        return ResponseEntity.ok(accountService.getTransactions(id, pageable));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('ACCOUNT_UPDATE')")
    @Operation(summary = "Update account status")
    public ResponseEntity<AccountResponse> updateStatus(@PathVariable Long id,
                                                         @RequestParam AccountStatus status) {
        return ResponseEntity.ok(accountService.updateStatus(id, status));
    }
}

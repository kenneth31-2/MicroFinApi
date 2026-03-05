package com.example.microFin.controllers;

import com.example.microFin.dto.request.ClientRequest;
import com.example.microFin.dto.response.Responses.AccountResponse;
import com.example.microFin.dto.response.Responses.ClientResponse;
import com.example.microFin.dto.response.Responses.LoanResponse;
import com.example.microFin.services.impl.AccountService;
import com.example.microFin.services.impl.ClientService;
import com.example.microFin.services.impl.LoanService;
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

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Client Management")
@SecurityRequirement(name = "bearerAuth")
public class ClientController {

    private final ClientService clientService;
    private final AccountService accountService;
    private final LoanService loanService;

    @PostMapping
    @PreAuthorize("hasAuthority('CLIENT_CREATE')")
    @Operation(summary = "Register a new client")
    public ResponseEntity<ClientResponse> create(@Valid @RequestBody ClientRequest.Create request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @Operation(summary = "List all clients")
    public ResponseEntity<Page<ClientResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(clientService.getAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @Operation(summary = "Get client by ID")
    public ResponseEntity<ClientResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.getById(id));
    }

    @GetMapping("/code/{code}")
    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @Operation(summary = "Get client by code")
    public ResponseEntity<ClientResponse> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(clientService.getByCode(code));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENT_UPDATE')")
    @Operation(summary = "Update client")
    public ResponseEntity<ClientResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody ClientRequest.Update request) {
        return ResponseEntity.ok(clientService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('CLIENT_DELETE')")
    @Operation(summary = "Delete client")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/accounts")
    @PreAuthorize("hasAuthority('ACCOUNT_READ')")
    @Operation(summary = "Get client accounts")
    public ResponseEntity<List<AccountResponse>> getAccounts(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getByClientId(id));
    }

    @GetMapping("/{id}/loans")
    @PreAuthorize("hasAuthority('LOAN_READ')")
    @Operation(summary = "Get client loans")
    public ResponseEntity<Page<LoanResponse>> getLoans(@PathVariable Long id, Pageable pageable) {
        return ResponseEntity.ok(loanService.getByClientId(id, pageable));
    }
}

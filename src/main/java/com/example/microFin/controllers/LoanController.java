package com.example.microFin.controllers;

import com.example.microFin.dto.request.LoanApprovalRequest;
import com.example.microFin.dto.request.LoanCreateRequest;
import com.example.microFin.dto.response.Responses.LoanResponse;
import com.example.microFin.dto.response.Responses.RepaymentScheduleResponse;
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
import java.util.Map;

@RestController
@RequestMapping("/loans")
@RequiredArgsConstructor
@Tag(name = "Loan Management")
@SecurityRequirement(name = "bearerAuth")
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    @PreAuthorize("hasAuthority('LOAN_CREATE')")
    @Operation(summary = "Submit a loan application")
    public ResponseEntity<LoanResponse> create(@Valid @RequestBody LoanCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.create(request));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('LOAN_READ')")
    @Operation(summary = "List all loans")
    public ResponseEntity<Page<LoanResponse>> getAll(Pageable pageable) {
        return ResponseEntity.ok(loanService.getAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('LOAN_READ')")
    @Operation(summary = "Get loan by ID")
    public ResponseEntity<LoanResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getById(id));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('LOAN_APPROVE')")
    @Operation(summary = "Approve a loan")
    public ResponseEntity<LoanResponse> approve(@PathVariable Long id,
                                                 @Valid @RequestBody LoanApprovalRequest request) {
        return ResponseEntity.ok(loanService.approve(id, request));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('LOAN_REJECT')")
    @Operation(summary = "Reject a loan")
    public ResponseEntity<LoanResponse> reject(@PathVariable Long id,
                                                @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(loanService.reject(id, body.get("reason")));
    }

    @PostMapping("/{id}/disburse")
    @PreAuthorize("hasAuthority('LOAN_DISBURSE')")
    @Operation(summary = "Disburse an approved loan")
    public ResponseEntity<LoanResponse> disburse(@PathVariable Long id,
                                                   @RequestParam Long accountId) {
        return ResponseEntity.ok(loanService.disburse(id, accountId));
    }

    @GetMapping("/{id}/schedule")
    @PreAuthorize("hasAuthority('LOAN_READ')")
    @Operation(summary = "Get repayment schedule")
    public ResponseEntity<List<RepaymentScheduleResponse>> getSchedule(@PathVariable Long id) {
        return ResponseEntity.ok(loanService.getSchedule(id));
    }
}

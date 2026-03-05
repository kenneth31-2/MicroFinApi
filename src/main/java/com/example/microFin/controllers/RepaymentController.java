package com.example.microFin.controllers;

import com.example.microFin.dto.request.RepaymentCreateRequest;
import com.example.microFin.dto.response.Responses.RepaymentResponse;
import com.example.microFin.services.impl.RepaymentService;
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
@RequestMapping("/repayments")
@RequiredArgsConstructor
@Tag(name = "Repayment Management")
@SecurityRequirement(name = "bearerAuth")
public class RepaymentController {

    private final RepaymentService repaymentService;

    @PostMapping
    @PreAuthorize("hasAuthority('REPAYMENT_CREATE')")
    @Operation(summary = "Process a loan repayment")
    public ResponseEntity<RepaymentResponse> processRepayment(@Valid @RequestBody RepaymentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repaymentService.processRepayment(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('REPAYMENT_READ')")
    @Operation(summary = "Get repayment by ID")
    public ResponseEntity<RepaymentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(repaymentService.getById(id));
    }

    @GetMapping("/loan/{loanId}")
    @PreAuthorize("hasAuthority('REPAYMENT_READ')")
    @Operation(summary = "Get all repayments for a loan")
    public ResponseEntity<Page<RepaymentResponse>> getByLoan(@PathVariable Long loanId, Pageable pageable) {
        return ResponseEntity.ok(repaymentService.getByLoanId(loanId, pageable));
    }
}

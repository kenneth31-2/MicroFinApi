package com.example.microFin.dto.request;

import com.example.microFin.entity.Loan;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record LoanCreateRequest(
        @NotNull Long clientId,
        @NotNull @DecimalMin("1.00") BigDecimal principalAmount,
        @NotNull @DecimalMin("0.01") @DecimalMax("100.00") BigDecimal interestRate,
        @NotNull @Min(1) @Max(360) Integer termMonths,
        @NotNull Loan.InterestType interestType,
        String purpose
) {}

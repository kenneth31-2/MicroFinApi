package com.example.microFin.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record LoanApprovalRequest(
        @NotNull @DecimalMin("1.00") BigDecimal approvedAmount,
        String notes
) {}

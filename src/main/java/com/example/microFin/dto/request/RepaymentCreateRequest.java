package com.example.microFin.dto.request;

import com.example.microFin.entity.Repayment;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RepaymentCreateRequest(
        @NotNull Long loanId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull Repayment.PaymentMethod paymentMethod,
        String notes
) {}

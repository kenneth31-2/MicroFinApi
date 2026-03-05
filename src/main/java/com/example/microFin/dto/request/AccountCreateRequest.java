package com.example.microFin.dto.request;

import com.example.microFin.entity.Account;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record AccountCreateRequest(
        @NotNull Long clientId,
        @NotNull Account.AccountType type,
        @DecimalMin("0.00") BigDecimal interestRate
) {}

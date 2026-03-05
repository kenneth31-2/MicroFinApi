package com.example.microFin.dto.request;

import com.example.microFin.entity.Account;
import com.example.microFin.entity.Client;
import com.example.microFin.entity.Loan;
import com.example.microFin.entity.Repayment.PaymentMethod;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ClientRequest {
    public record Create(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank String nationalId,
            @NotBlank @Pattern(regexp = "^\\+?[0-9]{8,15}$") String phone,
            @Email String email,
            @NotBlank String address,
            @NotNull @Past LocalDate dateOfBirth
    ) {}

    public record Update(
            String firstName,
            String lastName,
            String phone,
            @Email String email,
            String address,
            Client.ClientStatus status
    ) {}
}

class AccountRequest {
    public record Create(
            @NotNull Long clientId,
            @NotNull Account.AccountType type,
            @DecimalMin("0.00") BigDecimal interestRate
    ) {}

    public record Deposit(
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String description
    ) {}

    public record Withdraw(
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            String description
    ) {}
}

class LoanRequest {
    public record Create(
            @NotNull Long clientId,
            @NotNull @DecimalMin("1.00") BigDecimal principalAmount,
            @NotNull @DecimalMin("0.01") @DecimalMax("100.00") BigDecimal interestRate,
            @NotNull @Min(1) @Max(360) Integer termMonths,
            @NotNull Loan.InterestType interestType,
            String purpose
    ) {}

    public record Approve(
            @NotNull @DecimalMin("1.00") BigDecimal approvedAmount,
            String notes
    ) {}

    public record Reject(
            @NotBlank String reason
    ) {}
}

class RepaymentRequest {
    public record Create(
            @NotNull Long loanId,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotNull PaymentMethod paymentMethod,
            String notes
    ) {}
}

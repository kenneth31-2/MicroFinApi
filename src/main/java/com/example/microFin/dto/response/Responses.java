package com.example.microFin.dto.response;

import com.example.microFin.entity.*;
import com.example.microFin.entity.Account.AccountStatus;
import com.example.microFin.entity.Account.AccountType;
import com.example.microFin.entity.Client.ClientStatus;
import com.example.microFin.entity.Loan.InterestType;
import com.example.microFin.entity.Loan.LoanStatus;
import com.example.microFin.entity.Repayment.PaymentMethod;
import com.example.microFin.entity.RepaymentSchedule.ScheduleStatus;
import com.example.microFin.entity.Transaction.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public class Responses {

    public record AuthResponse(String accessToken, String refreshToken, UserResponse user) {}

    public record UserResponse(
            Long id, String firstName, String lastName, String email,
            String username, Role role, Set<Permission> extraPermissions,
            boolean enabled, LocalDateTime createdAt
    ) {}

    public record ClientResponse(
            Long id, String clientCode, String firstName, String lastName,
            String nationalId, String phone, String email, String address,
            LocalDate dateOfBirth, ClientStatus status, LocalDateTime createdAt
    ) {}

    public record AccountResponse(
            Long id, String accountNumber, Long clientId, String clientName,
            AccountType type, BigDecimal balance, BigDecimal interestRate,
            AccountStatus status, LocalDateTime createdAt
    ) {}

    public record TransactionResponse(
            Long id, String reference, Long accountId, String accountNumber,
            TransactionType type, BigDecimal amount, BigDecimal balanceBefore,
            BigDecimal balanceAfter, String description, LocalDateTime transactionDate
    ) {}

    public record LoanResponse(
            Long id, String loanNumber, Long clientId, String clientName,
            Long loanOfficerId, String loanOfficerName,
            BigDecimal principalAmount, BigDecimal approvedAmount,
            BigDecimal interestRate, Integer termMonths, InterestType interestType,
            LoanStatus status, BigDecimal totalInterest, BigDecimal totalAmount,
            BigDecimal paidAmount, BigDecimal remainingAmount,
            LocalDate applicationDate, LocalDate approvalDate,
            LocalDate disbursementDate, LocalDate maturityDate,
            String purpose, LocalDateTime createdAt
    ) {}

    public record RepaymentScheduleResponse(
            Long id, Integer installmentNumber, LocalDate dueDate,
            BigDecimal principalAmount, BigDecimal interestAmount,
            BigDecimal totalAmount, BigDecimal paidAmount,
            BigDecimal remainingBalance, ScheduleStatus status
    ) {}

    public record RepaymentResponse(
            Long id, String reference, Long loanId, String loanNumber,
            BigDecimal amount, BigDecimal principalPaid, BigDecimal interestPaid,
            BigDecimal penaltyPaid, PaymentMethod paymentMethod,
            LocalDateTime paymentDate, String notes
    ) {}

    public record PageResponse<T>(
            java.util.List<T> content, int page, int size,
            long totalElements, int totalPages, boolean last
    ) {}
}

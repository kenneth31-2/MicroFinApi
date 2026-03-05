package com.example.microFin.services.impl;

import com.example.microFin.entity.Account;
import com.example.microFin.entity.Loan;
import com.example.microFin.entity.Loan.LoanStatus;
import com.example.microFin.entity.Repayment;
import com.example.microFin.entity.Transaction;
import com.example.microFin.entity.Transaction.TransactionType;
import com.example.microFin.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;
    private final LoanRepository loanRepository;
    private final RepaymentRepository repaymentRepository;
    private final TransactionRepository transactionRepository;

    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalClients", clientRepository.count());
        stats.put("totalAccounts", accountRepository.count());
        stats.put("totalLoans", loanRepository.count());

        stats.put("pendingLoans", loanRepository.countByStatus(LoanStatus.PENDING));
        stats.put("activeLoans", loanRepository.countByStatus(LoanStatus.ACTIVE));
        stats.put("closedLoans", loanRepository.countByStatus(LoanStatus.CLOSED));
        stats.put("defaultedLoans", loanRepository.countByStatus(LoanStatus.DEFAULTED));

        BigDecimal totalDisbursed = loanRepository.findByStatus(LoanStatus.ACTIVE).stream()
                .map(Loan::getApprovedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalDisbursedAmount", totalDisbursed);

        BigDecimal totalOutstanding = loanRepository.findByStatus(LoanStatus.ACTIVE).stream()
                .map(Loan::getRemainingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalOutstandingAmount", totalOutstanding);

        BigDecimal totalDeposits = accountRepository.findAll().stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        stats.put("totalDeposits", totalDeposits);

        return stats;
    }

    public Map<String, Object> getPortfolioReport() {
        Map<String, Object> report = new HashMap<>();

        Map<String, Long> loansByStatus = new HashMap<>();
        for (LoanStatus status : LoanStatus.values()) {
            loansByStatus.put(status.name(), loanRepository.countByStatus(status));
        }
        report.put("loansByStatus", loansByStatus);

        List<Map<String, Object>> overdueLoans = loanRepository
                .findOverdueLoans(LocalDate.now()).stream()
                .map(l -> {
                    Map<String, Object> m = new HashMap<>();
                    m.put("loanNumber", l.getLoanNumber());
                    m.put("clientName", l.getClient().getFullName());
                    m.put("remainingAmount", l.getRemainingAmount());
                    m.put("maturityDate", l.getMaturityDate());
                    return m;
                }).toList();
        report.put("overdueLoans", overdueLoans);
        report.put("overdueCount", overdueLoans.size());

        return report;
    }

    public Map<String, Object> getFinancialReport(LocalDateTime start, LocalDateTime end) {
        Map<String, Object> report = new HashMap<>();

        var transactions = transactionRepository.findByDateRange(start, end, org.springframework.data.domain.Pageable.unpaged());
        var repayments = repaymentRepository.findByPaymentDateBetween(start, end);

        BigDecimal totalDeposited = transactions.getContent().stream()
                .filter(t -> t.getType() == TransactionType.DEPOSIT)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalWithdrawn = transactions.getContent().stream()
                .filter(t -> t.getType() == TransactionType.WITHDRAWAL)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRepaid = repayments.stream()
                .map(Repayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalInterestCollected = repayments.stream()
                .map(Repayment::getInterestPaid)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.put("period", Map.of("start", start, "end", end));
        report.put("totalDeposited", totalDeposited);
        report.put("totalWithdrawn", totalWithdrawn);
        report.put("totalRepaid", totalRepaid);
        report.put("totalInterestCollected", totalInterestCollected);
        report.put("transactionCount", transactions.getTotalElements());
        report.put("repaymentCount", repayments.size());

        return report;
    }
}
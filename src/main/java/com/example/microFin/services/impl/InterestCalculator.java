package com.example.microFin.services.impl;

import com.example.microFin.entity.Loan.InterestType;
import com.example.microFin.entity.RepaymentSchedule;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class InterestCalculator {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final int SCALE = 2;

    public BigDecimal calculateTotalInterest(BigDecimal principal, BigDecimal annualRate,
                                              int termMonths, InterestType type) {
        BigDecimal monthlyRate = annualRate.divide(HUNDRED, 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);

        return switch (type) {
            case FLAT -> principal.multiply(monthlyRate).multiply(BigDecimal.valueOf(termMonths))
                    .setScale(SCALE, RoundingMode.HALF_UP);
            case DECLINING_BALANCE -> calculateDecliningInterest(principal, monthlyRate, termMonths);
        };
    }

    private BigDecimal calculateDecliningInterest(BigDecimal principal, BigDecimal monthlyRate, int termMonths) {
        BigDecimal totalInterest = BigDecimal.ZERO;
        BigDecimal balance = principal;
        BigDecimal monthlyPrincipal = principal.divide(BigDecimal.valueOf(termMonths), 10, RoundingMode.HALF_UP);

        for (int i = 0; i < termMonths; i++) {
            BigDecimal interest = balance.multiply(monthlyRate).setScale(SCALE, RoundingMode.HALF_UP);
            totalInterest = totalInterest.add(interest);
            balance = balance.subtract(monthlyPrincipal);
        }
        return totalInterest.setScale(SCALE, RoundingMode.HALF_UP);
    }

    public List<RepaymentSchedule> generateSchedule(com.example.microFin.entity.Loan loan) {
        List<RepaymentSchedule> schedules = new ArrayList<>();
        int terms = loan.getTermMonths();
        BigDecimal monthlyRate = loan.getInterestRate().divide(HUNDRED, 10, RoundingMode.HALF_UP)
                .divide(BigDecimal.valueOf(12), 10, RoundingMode.HALF_UP);
        BigDecimal principal = loan.getApprovedAmount();
        LocalDate startDate = loan.getDisbursementDate() != null ? loan.getDisbursementDate() : LocalDate.now();

        if (loan.getInterestType() == InterestType.FLAT) {
            BigDecimal monthlyPrincipal = principal.divide(BigDecimal.valueOf(terms), SCALE, RoundingMode.HALF_UP);
            BigDecimal monthlyInterest = principal.multiply(monthlyRate).setScale(SCALE, RoundingMode.HALF_UP);
            BigDecimal monthlyPayment = monthlyPrincipal.add(monthlyInterest);
            BigDecimal balance = principal;

            for (int i = 1; i <= terms; i++) {
                balance = balance.subtract(monthlyPrincipal);
                schedules.add(buildSchedule(loan, i, startDate.plusMonths(i),
                        monthlyPrincipal, monthlyInterest, monthlyPayment, balance));
            }
        } else {
            BigDecimal emi = calculateEmi(principal, monthlyRate, terms);
            BigDecimal balance = principal;

            for (int i = 1; i <= terms; i++) {
                BigDecimal interest = balance.multiply(monthlyRate).setScale(SCALE, RoundingMode.HALF_UP);
                BigDecimal principalPart = emi.subtract(interest).setScale(SCALE, RoundingMode.HALF_UP);
                balance = balance.subtract(principalPart).max(BigDecimal.ZERO);
                schedules.add(buildSchedule(loan, i, startDate.plusMonths(i),
                        principalPart, interest, emi, balance));
            }
        }
        return schedules;
    }

    private BigDecimal calculateEmi(BigDecimal principal, BigDecimal monthlyRate, int terms) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(terms), SCALE, RoundingMode.HALF_UP);
        }
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal pow = onePlusR.pow(terms, new MathContext(10, RoundingMode.HALF_UP));
        return principal.multiply(monthlyRate).multiply(pow)
                .divide(pow.subtract(BigDecimal.ONE), SCALE, RoundingMode.HALF_UP);
    }

    private RepaymentSchedule buildSchedule(com.example.microFin.entity.Loan loan, int installment,
                                              LocalDate dueDate, BigDecimal principal,
                                              BigDecimal interest, BigDecimal total, BigDecimal balance) {
        return RepaymentSchedule.builder()
                .loan(loan)
                .installmentNumber(installment)
                .dueDate(dueDate)
                .principalAmount(principal)
                .interestAmount(interest)
                .totalAmount(total)
                .remainingBalance(balance)
                .build();
    }
}

package com.example.microFin.services.impl;

import com.example.microFin.dto.request.RepaymentCreateRequest;
import com.example.microFin.dto.response.Responses.RepaymentResponse;
import com.example.microFin.entity.*;
import com.example.microFin.entity.Loan.LoanStatus;
import com.example.microFin.entity.RepaymentSchedule.ScheduleStatus;
import com.example.microFin.entity.Transaction.TransactionType;
import com.example.microFin.exception.BusinessException;
import com.example.microFin.repositories.AccountRepository;
import com.example.microFin.repositories.RepaymentRepository;
import com.example.microFin.repositories.RepaymentScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RepaymentService {

    private final RepaymentRepository repaymentRepository;
    private final RepaymentScheduleRepository scheduleRepository;
    private final AccountRepository accountRepository;
    private final LoanService loanService;
    private final AccountService accountService;

    @Transactional
    public RepaymentResponse processRepayment(RepaymentCreateRequest request) {
        Loan loan = loanService.findEntityById(request.loanId());
        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.DISBURSED) {
            throw BusinessException.badRequest("Loan is not active");
        }
        if (request.amount().compareTo(loan.getRemainingAmount()) > 0) {
            throw BusinessException.badRequest("Payment exceeds remaining balance");
        }

        List<RepaymentSchedule> pendingSchedules = scheduleRepository
                .findByLoanIdAndStatus(loan.getId(), ScheduleStatus.PENDING);
        pendingSchedules.addAll(scheduleRepository.findByLoanIdAndStatus(loan.getId(), ScheduleStatus.OVERDUE));
        pendingSchedules.addAll(scheduleRepository.findByLoanIdAndStatus(loan.getId(), ScheduleStatus.PARTIALLY_PAID));
        pendingSchedules.sort((a, b) -> a.getInstallmentNumber().compareTo(b.getInstallmentNumber()));

        BigDecimal remaining = request.amount();
        BigDecimal principalPaid = BigDecimal.ZERO;
        BigDecimal interestPaid = BigDecimal.ZERO;

        for (RepaymentSchedule schedule : pendingSchedules) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal scheduleRemaining = schedule.getTotalAmount().subtract(schedule.getPaidAmount());
            BigDecimal payment = remaining.min(scheduleRemaining);

            BigDecimal interestPortion = schedule.getInterestAmount()
                    .subtract(schedule.getPaidAmount().min(schedule.getInterestAmount()));
            BigDecimal interestPayment = payment.min(interestPortion);
            BigDecimal principalPayment = payment.subtract(interestPayment);

            interestPaid = interestPaid.add(interestPayment);
            principalPaid = principalPaid.add(principalPayment);

            schedule.setPaidAmount(schedule.getPaidAmount().add(payment));
            remaining = remaining.subtract(payment);

            if (schedule.getPaidAmount().compareTo(schedule.getTotalAmount()) >= 0) {
                schedule.setStatus(ScheduleStatus.PAID);
            } else {
                schedule.setStatus(ScheduleStatus.PARTIALLY_PAID);
            }
            scheduleRepository.save(schedule);
        }

        loan.setPaidAmount(loan.getPaidAmount().add(request.amount()));
        loan.setRemainingAmount(loan.getRemainingAmount().subtract(request.amount()));

        if (loan.getRemainingAmount().compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus(LoanStatus.CLOSED);
        }

        var clientAccounts = accountRepository.findByClientIdAndStatus(
                loan.getClient().getId(), Account.AccountStatus.ACTIVE);
        if (!clientAccounts.isEmpty()) {
            var account = clientAccounts.get(0);
            BigDecimal balanceBefore = account.getBalance();
            account.setBalance(balanceBefore.subtract(request.amount()).max(BigDecimal.ZERO));
            accountRepository.save(account);
            accountService.saveTransaction(account, TransactionType.LOAN_REPAYMENT,
                    request.amount(), balanceBefore, account.getBalance(),
                    "Loan repayment: " + loan.getLoanNumber());
        }

        Repayment repayment = Repayment.builder()
                .reference("RPY-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase())
                .loan(loan)
                .amount(request.amount())
                .principalPaid(principalPaid)
                .interestPaid(interestPaid)
                .paymentMethod(request.paymentMethod())
                .notes(request.notes())
                .build();

        return toResponse(repaymentRepository.save(repayment));
    }

    public Page<RepaymentResponse> getByLoanId(Long loanId, Pageable pageable) {
        return repaymentRepository.findByLoanId(loanId, pageable).map(this::toResponse);
    }

    public RepaymentResponse getById(Long id) {
        return repaymentRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> BusinessException.notFound("Repayment not found: " + id));
    }

    public RepaymentResponse toResponse(Repayment r) {
        return new RepaymentResponse(r.getId(), r.getReference(), r.getLoan().getId(),
                r.getLoan().getLoanNumber(), r.getAmount(), r.getPrincipalPaid(),
                r.getInterestPaid(), r.getPenaltyPaid(), r.getPaymentMethod(),
                r.getPaymentDate(), r.getNotes());
    }
}

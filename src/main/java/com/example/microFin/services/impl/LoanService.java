package com.example.microFin.services.impl;

import com.example.microFin.dto.request.LoanApprovalRequest;
import com.example.microFin.dto.request.LoanCreateRequest;
import com.example.microFin.dto.response.Responses.LoanResponse;
import com.example.microFin.dto.response.Responses.RepaymentScheduleResponse;
import com.example.microFin.entity.Account.AccountStatus;
import com.example.microFin.entity.Loan;
import com.example.microFin.entity.Loan.LoanStatus;
import com.example.microFin.entity.RepaymentSchedule;
import com.example.microFin.entity.Transaction.TransactionType;
import com.example.microFin.entity.User;
import com.example.microFin.exception.BusinessException;
import com.example.microFin.repositories.AccountRepository;
import com.example.microFin.repositories.LoanRepository;
import com.example.microFin.repositories.RepaymentScheduleRepository;
import com.example.microFin.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final RepaymentScheduleRepository scheduleRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final ClientService clientService;
    private final AccountService accountService;
    private final InterestCalculator interestCalculator;

    @Transactional
    public LoanResponse create(LoanCreateRequest request) {
        var client = clientService.findById(request.clientId());
        var currentUser = getCurrentUser();
        Loan loan = Loan.builder()
                .loanNumber(generateLoanNumber())
                .client(client)
                .loanOfficer(currentUser)
                .principalAmount(request.principalAmount())
                .approvedAmount(request.principalAmount())
                .interestRate(request.interestRate())
                .termMonths(request.termMonths())
                .interestType(request.interestType())
                .applicationDate(LocalDate.now())
                .purpose(request.purpose())
                .build();
        return toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse approve(Long id, LoanApprovalRequest request) {
        Loan loan = findEntityById(id);
        if (loan.getStatus() != LoanStatus.PENDING && loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw BusinessException.badRequest("Loan cannot be approved in current state: " + loan.getStatus());
        }
        BigDecimal totalInterest = interestCalculator.calculateTotalInterest(
                request.approvedAmount(), loan.getInterestRate(),
                loan.getTermMonths(), loan.getInterestType());

        loan.setApprovedAmount(request.approvedAmount());
        loan.setTotalInterest(totalInterest);
        loan.setTotalAmount(request.approvedAmount().add(totalInterest));
        loan.setRemainingAmount(request.approvedAmount().add(totalInterest));
        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovalDate(LocalDate.now());
        return toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse reject(Long id, String reason) {
        Loan loan = findEntityById(id);
        if (loan.getStatus() != LoanStatus.PENDING && loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw BusinessException.badRequest("Loan cannot be rejected in current state");
        }
        loan.setStatus(LoanStatus.REJECTED);
        loan.setRejectionReason(reason);
        return toResponse(loanRepository.save(loan));
    }

    @Transactional
    public LoanResponse disburse(Long id, Long accountId) {
        Loan loan = findEntityById(id);
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw BusinessException.badRequest("Loan must be approved before disbursement");
        }
        var account = accountService.findById(accountId);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw BusinessException.badRequest("Account is not active");
        }
        if (!account.getClient().getId().equals(loan.getClient().getId())) {
            throw BusinessException.badRequest("Account does not belong to loan client");
        }

        LocalDate disbursementDate = LocalDate.now();
        loan.setStatus(LoanStatus.DISBURSED);
        loan.setDisbursementDate(disbursementDate);
        loan.setMaturityDate(disbursementDate.plusMonths(loan.getTermMonths()));
        loanRepository.save(loan);

        List<RepaymentSchedule> schedules = interestCalculator.generateSchedule(loan);
        scheduleRepository.saveAll(schedules);

        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.add(loan.getApprovedAmount()));
        accountRepository.save(account);
        accountService.saveTransaction(account, TransactionType.LOAN_DISBURSEMENT,
                loan.getApprovedAmount(), balanceBefore, account.getBalance(),
                "Loan disbursement: " + loan.getLoanNumber());

        loan.setStatus(LoanStatus.ACTIVE);
        return toResponse(loanRepository.save(loan));
    }

    public LoanResponse getById(Long id) {
        return toResponse(findEntityById(id));
    }

    public Page<LoanResponse> getAll(Pageable pageable) {
        return loanRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<LoanResponse> getByClientId(Long clientId, Pageable pageable) {
        return loanRepository.findByClientId(clientId, pageable).map(this::toResponse);
    }

    public List<RepaymentScheduleResponse> getSchedule(Long loanId) {
        return scheduleRepository.findByLoanIdOrderByInstallmentNumber(loanId)
                .stream().map(this::toScheduleResponse).toList();
    }

    Loan findEntityById(Long id) {
        return loanRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Loan not found: " + id));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username).orElse(null);
    }

    private String generateLoanNumber() {
        return "LN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }

    public LoanResponse toResponse(Loan l) {
        return new LoanResponse(l.getId(), l.getLoanNumber(), l.getClient().getId(),
                l.getClient().getFullName(),
                l.getLoanOfficer() != null ? l.getLoanOfficer().getId() : null,
                l.getLoanOfficer() != null ? l.getLoanOfficer().getFullName() : null,
                l.getPrincipalAmount(), l.getApprovedAmount(), l.getInterestRate(),
                l.getTermMonths(), l.getInterestType(), l.getStatus(),
                l.getTotalInterest(), l.getTotalAmount(), l.getPaidAmount(),
                l.getRemainingAmount(), l.getApplicationDate(), l.getApprovalDate(),
                l.getDisbursementDate(), l.getMaturityDate(), l.getPurpose(), l.getCreatedAt());
    }

    public RepaymentScheduleResponse toScheduleResponse(RepaymentSchedule s) {
        return new RepaymentScheduleResponse(s.getId(), s.getInstallmentNumber(), s.getDueDate(),
                s.getPrincipalAmount(), s.getInterestAmount(), s.getTotalAmount(),
                s.getPaidAmount(), s.getRemainingBalance(), s.getStatus());
    }
}

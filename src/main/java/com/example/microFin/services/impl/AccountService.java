package com.example.microFin.services.impl;

import com.example.microFin.dto.request.AccountCreateRequest;
import com.example.microFin.dto.request.TransactionRequest;
import com.example.microFin.dto.response.Responses.AccountResponse;
import com.example.microFin.dto.response.Responses.TransactionResponse;
import com.example.microFin.entity.Account;
import com.example.microFin.entity.Client;
import com.example.microFin.entity.Transaction;
import com.example.microFin.entity.Transaction.TransactionType;
import com.example.microFin.exception.BusinessException;
import com.example.microFin.repositories.AccountRepository;
import com.example.microFin.repositories.TransactionRepository;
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
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final com.example.microFin.services.impl.ClientService clientService;

    @Transactional
    public AccountResponse create(AccountCreateRequest request) {
        Client client = clientService.findById(request.clientId());
        Account account = Account.builder()
                .accountNumber(generateAccountNumber())
                .client(client)
                .type(request.type())
                .interestRate(request.interestRate() != null ? request.interestRate() : BigDecimal.ZERO)
                .build();
        return toResponse(accountRepository.save(account));
    }

    @Transactional
    public TransactionResponse deposit(Long accountId, TransactionRequest request) {
        Account account = findById(accountId);
        validateAccountActive(account);
        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.add(request.amount()));
        accountRepository.save(account);
        return saveTransaction(account, TransactionType.DEPOSIT, request.amount(),
                balanceBefore, account.getBalance(), request.description());
    }

    @Transactional
    public TransactionResponse withdraw(Long accountId, TransactionRequest request) {
        Account account = findById(accountId);
        validateAccountActive(account);
        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw BusinessException.badRequest("Insufficient balance");
        }
        BigDecimal balanceBefore = account.getBalance();
        account.setBalance(balanceBefore.subtract(request.amount()));
        accountRepository.save(account);
        return saveTransaction(account, TransactionType.WITHDRAWAL, request.amount(),
                balanceBefore, account.getBalance(), request.description());
    }

    public AccountResponse getById(Long id) {
        return toResponse(findById(id));
    }

    public List<AccountResponse> getByClientId(Long clientId) {
        return accountRepository.findByClientId(clientId).stream().map(this::toResponse).toList();
    }

    public Page<AccountResponse> getAll(Pageable pageable) {
        return accountRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<TransactionResponse> getTransactions(Long accountId, Pageable pageable) {
        return transactionRepository.findByAccountId(accountId, pageable).map(this::toTransactionResponse);
    }

    @Transactional
    public AccountResponse updateStatus(Long id, Account.AccountStatus status) {
        Account account = findById(id);
        account.setStatus(status);
        return toResponse(accountRepository.save(account));
    }

    Account findById(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("Account not found: " + id));
    }

    Account findByNumber(String number) {
        return accountRepository.findByAccountNumber(number)
                .orElseThrow(() -> BusinessException.notFound("Account not found: " + number));
    }

    private void validateAccountActive(Account account) {
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw BusinessException.badRequest("Account is not active");
        }
    }

    TransactionResponse saveTransaction(Account account, TransactionType type, BigDecimal amount,
                                                BigDecimal balanceBefore, BigDecimal balanceAfter, String description) {
        Transaction transaction = Transaction.builder()
                .reference(generateReference())
                .account(account)
                .type(type)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(balanceAfter)
                .description(description)
                .build();
        return toTransactionResponse(transactionRepository.save(transaction));
    }

    private String generateAccountNumber() {
        return "ACC" + System.currentTimeMillis();
    }

    private String generateReference() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
    }

    public AccountResponse toResponse(Account a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getClient().getId(),
                a.getClient().getFullName(), a.getType(), a.getBalance(),
                a.getInterestRate(), a.getStatus(), a.getCreatedAt());
    }

    public TransactionResponse toTransactionResponse(Transaction t) {
        return new TransactionResponse(t.getId(), t.getReference(), t.getAccount().getId(),
                t.getAccount().getAccountNumber(), t.getType(), t.getAmount(),
                t.getBalanceBefore(), t.getBalanceAfter(), t.getDescription(), t.getTransactionDate());
    }
}

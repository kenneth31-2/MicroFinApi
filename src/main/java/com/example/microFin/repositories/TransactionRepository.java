package com.example.microFin.repositories;

import com.example.microFin.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findByAccountId(Long accountId, Pageable pageable);
    Optional<Transaction> findByReference(String reference);

    @Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId AND t.transactionDate BETWEEN :start AND :end")
    Page<Transaction> findByAccountIdAndDateRange(Long accountId, LocalDateTime start, LocalDateTime end, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.transactionDate BETWEEN :start AND :end")
    Page<Transaction> findByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable);
}

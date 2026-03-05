package com.example.microFin.repositories;

import com.example.microFin.entity.Repayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RepaymentRepository extends JpaRepository<Repayment, Long> {
    Page<Repayment> findByLoanId(Long loanId, Pageable pageable);
    Optional<Repayment> findByReference(String reference);
    List<Repayment> findByPaymentDateBetween(LocalDateTime start, LocalDateTime end);
}

package com.example.microFin.repositories;

import com.example.microFin.entity.Loan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Long>, JpaSpecificationExecutor<Loan> {
    Optional<Loan> findByLoanNumber(String loanNumber);
    Page<Loan> findByClientId(Long clientId, Pageable pageable);
    List<Loan> findByStatus(Loan.LoanStatus status);
    List<Loan> findByClientIdAndStatus(Long clientId, Loan.LoanStatus status);

    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE' AND l.maturityDate < :date")
    List<Loan> findOverdueLoans(LocalDate date);

    @Query("SELECT COUNT(l) FROM Loan l WHERE l.status = :status")
    Long countByStatus(Loan.LoanStatus status);
}

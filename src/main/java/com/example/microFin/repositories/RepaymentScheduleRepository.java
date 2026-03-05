package com.example.microFin.repositories;

import com.example.microFin.entity.RepaymentSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RepaymentScheduleRepository extends JpaRepository<RepaymentSchedule, Long> {
    List<RepaymentSchedule> findByLoanIdOrderByInstallmentNumber(Long loanId);
    List<RepaymentSchedule> findByLoanIdAndStatus(Long loanId, RepaymentSchedule.ScheduleStatus status);
    List<RepaymentSchedule> findByDueDateBeforeAndStatusNot(LocalDate date, RepaymentSchedule.ScheduleStatus status);
}

package com.example.microFin.config;

import com.example.microFin.entity.RepaymentSchedule.ScheduleStatus;
import com.example.microFin.repositories.RepaymentScheduleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class LoanScheduler {

    private final RepaymentScheduleRepository scheduleRepository;

    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void markOverdueSchedules() {
        var overdueSchedules = scheduleRepository
                .findByDueDateBeforeAndStatusNot(LocalDate.now(), ScheduleStatus.PAID);
        overdueSchedules.forEach(s -> {
            if (s.getStatus() != ScheduleStatus.PARTIALLY_PAID) {
                s.setStatus(ScheduleStatus.OVERDUE);
            }
        });
        if (!overdueSchedules.isEmpty()) {
            scheduleRepository.saveAll(overdueSchedules);
            log.info("Marked {} schedules as overdue", overdueSchedules.size());
        }
    }
}

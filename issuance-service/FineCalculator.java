package com.tcs.lms.issuance.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Fine calculation (spec ISS-02 / Glossary FINE_PER_DAY).
 *
 * <pre>
 *   FINE_PER_DAY = Rs.5 (configurable constant)
 *   fineAmount   = max(0, (returnDate - dueDate).days * FINE_PER_DAY)
 * </pre>
 *
 * <p>The loan period (default 14 days, spec ISS-01) is also centralised here so
 * the due date and fine logic share one source of truth.</p>
 */
@Slf4j
@Component
public class FineCalculator {

    private final double finePerDay;
    private final int loanPeriodDays;

    public FineCalculator(
            @Value("${issuance.fine-per-day:5.0}") double finePerDay,
            @Value("${issuance.loan-period-days:14}") int loanPeriodDays) {
        this.finePerDay = finePerDay;
        this.loanPeriodDays = loanPeriodDays;
    }

    /** Due date for a book issued on the given date. */
    public LocalDate dueDateFrom(LocalDate issueDate) {
        return issueDate.plusDays(loanPeriodDays);
    }

    /** Number of days a return is overdue (0 if on time or early). */
    public long daysOverdue(LocalDate dueDate, LocalDate returnDate) {
        long days = ChronoUnit.DAYS.between(dueDate, returnDate);
        return Math.max(0, days);
    }

    /** Fine for returning on returnDate against dueDate: max(0, overdueDays * FINE_PER_DAY). */
    public double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        return daysOverdue(dueDate, returnDate) * finePerDay;
    }
}

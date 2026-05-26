package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.OverdueTrendStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface OverdueTrendStatsRepository extends JpaRepository<OverdueTrendStats, Long> {
    /** Last 30 days of overdue counts, ascending by date (chart data). */
    List<OverdueTrendStats> findByDateAfterOrderByDateAsc(LocalDate after);
}

package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.StaffPunctualityStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StaffPunctualityStatsRepository extends JpaRepository<StaffPunctualityStats, Long> {
    /** Latest computed period's scores for all staff (MANAGER view). */
    List<StaffPunctualityStats> findByPeriodStart(LocalDate periodStart);
}

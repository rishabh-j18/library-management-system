package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.WeeklyStaffStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WeeklyStaffStatsRepository extends JpaRepository<WeeklyStaffStats, Long> {
    Optional<WeeklyStaffStats> findFirstByOrderByComputedAtDesc();
}

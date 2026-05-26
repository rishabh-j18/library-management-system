package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.WeeklyBookStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WeeklyBookStatsRepository extends JpaRepository<WeeklyBookStats, Long> {
    /** Most recently computed top book (Spotlight). */
    Optional<WeeklyBookStats> findFirstByOrderByComputedAtDesc();
}

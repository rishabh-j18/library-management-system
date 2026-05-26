package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.FineStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FineStatsRepository extends JpaRepository<FineStats, Long> {
    /** Most recent summary for a given period type ("weekly" | "monthly"). */
    Optional<FineStats> findFirstByPeriodTypeOrderByComputedAtDesc(String periodType);
}

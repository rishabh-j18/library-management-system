package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.CategoryTrendStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CategoryTrendStatsRepository extends JpaRepository<CategoryTrendStats, Long> {
    List<CategoryTrendStats> findByPeriodStartOrderByIssueCountDesc(LocalDate periodStart);
}

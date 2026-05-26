package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.StaffActivitySummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StaffActivitySummaryRepository extends JpaRepository<StaffActivitySummary, Long> {
    List<StaffActivitySummary> findByWeekOf(LocalDate weekOf);
}

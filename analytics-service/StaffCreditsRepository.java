package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.StaffCredits;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaffCreditsRepository extends JpaRepository<StaffCredits, Long> {
    Optional<StaffCredits> findByStaffId(String staffId);
}

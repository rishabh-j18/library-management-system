package com.tcs.lms.analytics.repository;

import com.tcs.lms.analytics.entity.InventoryHealthStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryHealthStatsRepository extends JpaRepository<InventoryHealthStats, Long> {
    Optional<InventoryHealthStats> findFirstByOrderByComputedAtDesc();
}

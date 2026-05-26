package com.tcs.lms.issuance.repository;

import com.tcs.lms.issuance.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;

/**
 * Append-only audit log repository (spec ISS-11). Only insert + read are used;
 * no update/delete is ever performed by the service.
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    @Query("""
            SELECT a FROM AuditLog a
            WHERE (:eventType IS NULL OR a.eventType = :eventType)
              AND (:staffId IS NULL OR a.performedByStaffId = :staffId)
              AND (:from IS NULL OR a.timestamp >= :from)
              AND (:to IS NULL OR a.timestamp <= :to)
            ORDER BY a.timestamp DESC
            """)
    Page<AuditLog> search(@Param("eventType") String eventType,
                          @Param("staffId") String staffId,
                          @Param("from") Instant from,
                          @Param("to") Instant to,
                          Pageable pageable);
}

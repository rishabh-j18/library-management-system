package com.tcs.lms.issuance.service;

import com.tcs.lms.issuance.dto.response.AuditLogResponse;
import com.tcs.lms.issuance.entity.AuditLog;
import com.tcs.lms.issuance.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Append-only audit logging (spec ISS-11). Only writes and reads; never updates
 * or deletes. Event-type constants match the spec's enumerated set.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    // Event types (spec ISS-11)
    public static final String BOOK_ISSUED = "BOOK_ISSUED";
    public static final String BOOK_RETURNED = "BOOK_RETURNED";
    public static final String FINE_PAID = "FINE_PAID";
    public static final String CREDITS_APPLIED = "CREDITS_APPLIED";
    public static final String COPY_STATUS_CHANGED = "COPY_STATUS_CHANGED";

    /** Record a significant event (append-only). */
    @Transactional
    public void record(String eventType, String entityId, String staffId, String notes) {
        auditLogRepository.save(AuditLog.builder()
                .eventType(eventType)
                .entityId(entityId)
                .performedByStaffId(staffId)
                .timestamp(Instant.now())
                .notes(notes)
                .build());
        log.debug("Audit: {} entity={} staff={}", eventType, entityId, staffId);
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> search(String eventType, String staffId,
                                         Instant from, Instant to, Pageable pageable) {
        return auditLogRepository.search(eventType, staffId, from, to, pageable)
                .map(this::toResponse);
    }

    private AuditLogResponse toResponse(AuditLog a) {
        return AuditLogResponse.builder()
                .id(a.getId()).eventType(a.getEventType()).entityId(a.getEntityId())
                .performedByStaffId(a.getPerformedByStaffId())
                .timestamp(a.getTimestamp()).notes(a.getNotes())
                .build();
    }
}

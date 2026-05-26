package com.tcs.lms.issuance.repository;

import com.tcs.lms.issuance.entity.IssueRecord;
import com.tcs.lms.issuance.entity.IssueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface IssueRecordRepository extends JpaRepository<IssueRecord, Long> {

    List<IssueRecord> findByStatus(IssueStatus status);

    List<IssueRecord> findByIssuedByStaffId(String staffId);

    List<IssueRecord> findByIssuedByStaffIdAndStatus(String staffId, IssueStatus status);

    /** Open (ISSUED) record for a copy - used on return to find the loan. */
    Optional<IssueRecord> findFirstByCopyIdAndStatus(Long copyId, IssueStatus status);

    boolean existsByCopyIdAndStatus(Long copyId, IssueStatus status);

    /** Any open issues for a staff member (USR-05 active-issue check). */
    boolean existsByIssuedByStaffIdAndStatus(String staffId, IssueStatus status);

    /** Overdue: still ISSUED and due date before today (spec ISS-09). */
    @Query("SELECT r FROM IssueRecord r WHERE r.status = com.tcs.lms.issuance.entity.IssueStatus.ISSUED AND r.dueDate < :today")
    List<IssueRecord> findOverdue(@Param("today") LocalDate today);

    /** Records issued within a date window (report filters, spec ISS-12). */
    @Query("SELECT r FROM IssueRecord r WHERE (:from IS NULL OR r.issueDate >= :from) AND (:to IS NULL OR r.issueDate <= :to)")
    List<IssueRecord> findByIssueDateRange(@Param("from") LocalDate from, @Param("to") LocalDate to);

    /** Records with an outstanding (unpaid, non-zero) final fine (fine report). */
    @Query("SELECT r FROM IssueRecord r WHERE r.finalFineAmount > 0 AND (:finePaid IS NULL OR r.finePaid = :finePaid)")
    List<IssueRecord> findFines(@Param("finePaid") Boolean finePaid);
}

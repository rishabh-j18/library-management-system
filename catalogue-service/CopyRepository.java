package com.tcs.lms.catalogue.repository;

import com.tcs.lms.catalogue.entity.Copy;
import com.tcs.lms.catalogue.entity.CopyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for {@link Copy}. Soft-deleted copies auto-excluded by @SQLRestriction.
 */
@Repository
public interface CopyRepository extends JpaRepository<Copy, Long> {

    List<Copy> findByBookId(Long bookId);

    List<Copy> findByStatus(CopyStatus status);

    List<Copy> findByStatusAndRackNo(CopyStatus status, String rackNo);

    long countByBookIdAndStatus(Long bookId, CopyStatus status);

    boolean existsByBookIdAndStatus(Long bookId, CopyStatus status);
}

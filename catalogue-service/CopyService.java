package com.tcs.lms.catalogue.service;

import com.tcs.lms.catalogue.dto.request.CopyRequest;
import com.tcs.lms.catalogue.dto.response.CopyResponse;
import com.tcs.lms.catalogue.entity.Copy;
import com.tcs.lms.catalogue.entity.CopyStatus;
import com.tcs.lms.catalogue.exception.BusinessRuleException;
import com.tcs.lms.catalogue.exception.ResourceNotFoundException;
import com.tcs.lms.catalogue.repository.CopyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/**
 * Copies (Reference) module (spec CAT-04).
 *
 * <p>Each physical copy carries its own status. Status changes are validated
 * against the allowed transitions and keep the Inventory aggregate in sync via
 * {@link InventoryService}. The Issuance Service drives ISSUED/AVAILABLE
 * transitions over REST.</p>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CopyService {

    private final CopyRepository copyRepository;
    private final InventoryService inventoryService;

    // Allowed transitions (spec CAT-04).
    private static final Set<String> ALLOWED = Set.of(
            "AVAILABLE->ISSUED",
            "ISSUED->AVAILABLE",
            "ISSUED->LOST",
            "AVAILABLE->DAMAGED",
            "DAMAGED->AVAILABLE"
    );

    @Transactional(readOnly = true)
    public List<CopyResponse> getAll() {
        return copyRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CopyResponse getById(Long id) {
        return toResponse(require(id));
    }

    @Transactional(readOnly = true)
    public List<CopyResponse> filter(String status, String rackNo) {
        if (status == null) {
            return getAll();
        }
        CopyStatus cs = parseStatus(status);
        List<Copy> copies = (rackNo == null)
                ? copyRepository.findByStatus(cs)
                : copyRepository.findByStatusAndRackNo(cs, rackNo);
        return copies.stream().map(this::toResponse).toList();
    }

    /** Add a physical copy in AVAILABLE state; auto-increments inventory. */
    @Transactional
    public CopyResponse create(CopyRequest request) {
        Copy copy = Copy.builder()
                .bookId(request.getBookId())
                .rackNo(request.getRackNo())
                .status(CopyStatus.AVAILABLE)
                .build();
        Copy saved = copyRepository.save(copy);
        inventoryService.onCopyAdded(saved.getBookId());
        log.info("Created copy id={} for bookId={}", saved.getId(), saved.getBookId());
        return toResponse(saved);
    }

    /**
     * Update a copy (status and/or rack). Status changes are validated against
     * the allowed transition set and synced to Inventory.
     */
    @Transactional
    public CopyResponse update(CopyRequest request) {
        if (request.getId() == null) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST, "Copy id is required for update");
        }
        Copy copy = require(request.getId());

        if (request.getRackNo() != null) {
            copy.setRackNo(request.getRackNo());
        }

        if (request.getStatus() != null) {
            CopyStatus target = parseStatus(request.getStatus());
            applyTransition(copy, target);
        }

        return toResponse(copyRepository.save(copy));
    }

    /** Mark a copy returned (status -> AVAILABLE). Called by the Issuance Service. */
    @Transactional
    public CopyResponse markReturned(Long copyId) {
        Copy copy = require(copyId);
        applyTransition(copy, CopyStatus.AVAILABLE);
        log.info("Copy id={} marked returned (AVAILABLE)", copyId);
        return toResponse(copyRepository.save(copy));
    }

    /** Soft delete; blocked if the copy is currently ISSUED. */
    @Transactional
    public void delete(Long id) {
        Copy copy = require(id);
        if (copy.getStatus() == CopyStatus.ISSUED) {
            throw new BusinessRuleException(HttpStatus.CONFLICT, "Cannot delete an ISSUED copy");
        }
        copy.setDeletedAt(Instant.now());
        copyRepository.save(copy);
        inventoryService.onCopyRemoved(copy.getBookId(), copy.getStatus());
        log.info("Soft-deleted copy id={}", id);
    }

    // --- internal helpers used by BookService ---

    @Transactional(readOnly = true)
    public int countByBook(Long bookId) {
        return copyRepository.findByBookId(bookId).size();
    }

    @Transactional(readOnly = true)
    public boolean hasIssuedCopies(Long bookId) {
        return copyRepository.existsByBookIdAndStatus(bookId, CopyStatus.ISSUED);
    }

    private void applyTransition(Copy copy, CopyStatus target) {
        CopyStatus current = copy.getStatus();
        if (current == target) {
            return;
        }
        String key = current + "->" + target;
        if (!ALLOWED.contains(key)) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Illegal copy status transition: " + key);
        }
        copy.setStatus(target);
        inventoryService.onCopyStatusChanged(copy.getBookId(), current, target);
    }

    private CopyStatus parseStatus(String status) {
        try {
            return CopyStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessRuleException(HttpStatus.BAD_REQUEST,
                    "Status must be one of: AVAILABLE, ISSUED, LOST, DAMAGED (got '" + status + "')");
        }
    }

    public CopyResponse toResponse(Copy c) {
        return CopyResponse.builder()
                .id(c.getId()).bookId(c.getBookId()).rackNo(c.getRackNo())
                .status(c.getStatus().name())
                .createdAt(c.getCreatedAt()).updatedAt(c.getUpdatedAt())
                .build();
    }

    private Copy require(Long id) {
        return copyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Copy not found"));
    }
}

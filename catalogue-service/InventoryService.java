package com.tcs.lms.catalogue.service;

import com.tcs.lms.catalogue.dto.request.InventoryRequest;
import com.tcs.lms.catalogue.dto.response.InventoryResponse;
import com.tcs.lms.catalogue.entity.CopyStatus;
import com.tcs.lms.catalogue.entity.Inventory;
import com.tcs.lms.catalogue.exception.ResourceNotFoundException;
import com.tcs.lms.catalogue.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Inventory module (spec CAT-03). Tracks aggregate counts per book, updated
 * automatically by the Copies module on add/status-change/delete. Manual
 * override is allowed for Admin corrections.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAll() {
        return inventoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public InventoryResponse getById(Long id) {
        return toResponse(require(id));
    }

    @Transactional
    public InventoryResponse create(InventoryRequest request) {
        Inventory inventory = Inventory.builder()
                .bookId(request.getBookId())
                .totalCopies(nz(request.getTotalCopies()))
                .availableCopies(nz(request.getAvailableCopies()))
                .issuedCopies(nz(request.getIssuedCopies()))
                .lostCopies(nz(request.getLostCopies()))
                .damagedCopies(nz(request.getDamagedCopies()))
                .build();
        Inventory saved = inventoryRepository.save(inventory);
        log.info("Created inventory id={} for bookId={}", saved.getId(), saved.getBookId());
        return toResponse(saved);
    }

    /** Manual override (Admin only) — spec CAT-03. */
    @Transactional
    public InventoryResponse update(Long id, InventoryRequest request) {
        Inventory inventory = require(id);
        if (request.getTotalCopies() != null) inventory.setTotalCopies(request.getTotalCopies());
        if (request.getAvailableCopies() != null) inventory.setAvailableCopies(request.getAvailableCopies());
        if (request.getIssuedCopies() != null) inventory.setIssuedCopies(request.getIssuedCopies());
        if (request.getLostCopies() != null) inventory.setLostCopies(request.getLostCopies());
        if (request.getDamagedCopies() != null) inventory.setDamagedCopies(request.getDamagedCopies());
        return toResponse(inventoryRepository.save(inventory));
    }

    @Transactional
    public void delete(Long id) {
        Inventory inventory = require(id);
        inventoryRepository.delete(inventory);
        log.info("Deleted inventory id={}", id);
    }

    // --- internal helpers used by BookService / CopyService ---

    /** Ensure an inventory row exists for a book (created at book creation). */
    @Transactional
    public Inventory ensureForBook(Long bookId) {
        return inventoryRepository.findByBookId(bookId)
                .orElseGet(() -> inventoryRepository.save(Inventory.builder().bookId(bookId).build()));
    }

    @Transactional(readOnly = true)
    public InventoryResponse getByBookId(Long bookId) {
        return inventoryRepository.findByBookId(bookId).map(this::toResponse).orElse(null);
    }

    /** A copy was added in AVAILABLE state: total++ and available++. */
    @Transactional
    public void onCopyAdded(Long bookId) {
        Inventory inv = ensureForBook(bookId);
        inv.setTotalCopies(inv.getTotalCopies() + 1);
        inv.setAvailableCopies(inv.getAvailableCopies() + 1);
        inventoryRepository.save(inv);
    }

    /** A copy moved between statuses: decrement old bucket, increment new bucket. */
    @Transactional
    public void onCopyStatusChanged(Long bookId, CopyStatus from, CopyStatus to) {
        if (from == to) {
            return;
        }
        Inventory inv = ensureForBook(bookId);
        adjust(inv, from, -1);
        adjust(inv, to, +1);
        inventoryRepository.save(inv);
    }

    /** A copy was (soft) deleted: total-- and decrement its current status bucket. */
    @Transactional
    public void onCopyRemoved(Long bookId, CopyStatus currentStatus) {
        Inventory inv = ensureForBook(bookId);
        inv.setTotalCopies(Math.max(0, inv.getTotalCopies() - 1));
        adjust(inv, currentStatus, -1);
        inventoryRepository.save(inv);
    }

    private void adjust(Inventory inv, CopyStatus status, int delta) {
        switch (status) {
            case AVAILABLE -> inv.setAvailableCopies(Math.max(0, inv.getAvailableCopies() + delta));
            case ISSUED -> inv.setIssuedCopies(Math.max(0, inv.getIssuedCopies() + delta));
            case LOST -> inv.setLostCopies(Math.max(0, inv.getLostCopies() + delta));
            case DAMAGED -> inv.setDamagedCopies(Math.max(0, inv.getDamagedCopies() + delta));
        }
    }

    public InventoryResponse toResponse(Inventory i) {
        if (i == null) {
            return null;
        }
        return InventoryResponse.builder()
                .id(i.getId()).bookId(i.getBookId())
                .totalCopies(i.getTotalCopies()).availableCopies(i.getAvailableCopies())
                .issuedCopies(i.getIssuedCopies()).lostCopies(i.getLostCopies())
                .damagedCopies(i.getDamagedCopies()).updatedAt(i.getUpdatedAt())
                .build();
    }

    private int nz(Integer v) {
        return v == null ? 0 : v;
    }

    private Inventory require(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found"));
    }
}

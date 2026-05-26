package com.tcs.lms.catalogue.service;

import com.tcs.lms.catalogue.dto.request.MetadataRequest;
import com.tcs.lms.catalogue.dto.response.MetadataResponse;
import com.tcs.lms.catalogue.entity.Metadata;
import com.tcs.lms.catalogue.exception.ResourceNotFoundException;
import com.tcs.lms.catalogue.repository.MetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Metadata module (spec CAT-02). Each book has exactly one Metadata record.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MetadataService {

    private final MetadataRepository metadataRepository;

    @Transactional(readOnly = true)
    public List<MetadataResponse> getAll() {
        return metadataRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public MetadataResponse getById(Long id) {
        return toResponse(require(id));
    }

    @Transactional
    public MetadataResponse create(MetadataRequest request) {
        Metadata saved = metadataRepository.save(fromRequest(new Metadata(), request));
        log.info("Created metadata id={} for bookId={}", saved.getId(), saved.getBookId());
        return toResponse(saved);
    }

    @Transactional
    public MetadataResponse update(Long id, MetadataRequest request) {
        Metadata metadata = require(id);
        fromRequest(metadata, request);
        return toResponse(metadataRepository.save(metadata));
    }

    @Transactional
    public void delete(Long id) {
        Metadata metadata = require(id);
        metadata.setDeletedAt(Instant.now());
        metadataRepository.save(metadata);
        log.info("Soft-deleted metadata id={}", id);
    }

    // --- internal helpers used by BookService ---

    @Transactional
    public Metadata createForBook(Long bookId, String language, Integer pageCount,
                                  Double price, Double rating, String publisher) {
        return metadataRepository.save(Metadata.builder()
                .bookId(bookId).language(language).pageCount(pageCount)
                .price(price).rating(rating).publisher(publisher).build());
    }

    @Transactional(readOnly = true)
    public MetadataResponse getByBookId(Long bookId) {
        return metadataRepository.findByBookId(bookId).map(this::toResponse).orElse(null);
    }

    /** Soft-delete the metadata record for a book (cascade from book delete). */
    @Transactional
    public void softDeleteByBook(Long bookId) {
        metadataRepository.findByBookId(bookId).ifPresent(m -> {
            m.setDeletedAt(Instant.now());
            metadataRepository.save(m);
        });
    }

    public MetadataResponse toResponse(Metadata m) {
        if (m == null) {
            return null;
        }
        return MetadataResponse.builder()
                .id(m.getId()).bookId(m.getBookId()).language(m.getLanguage())
                .pageCount(m.getPageCount()).price(m.getPrice()).rating(m.getRating())
                .publisher(m.getPublisher()).build();
    }

    private Metadata fromRequest(Metadata m, MetadataRequest r) {
        m.setBookId(r.getBookId());
        m.setLanguage(r.getLanguage());
        m.setPageCount(r.getPageCount());
        m.setPrice(r.getPrice());
        m.setRating(r.getRating());
        m.setPublisher(r.getPublisher());
        return m;
    }

    private Metadata require(Long id) {
        return metadataRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Metadata not found"));
    }
}

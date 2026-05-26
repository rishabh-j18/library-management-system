package com.tcs.lms.catalogue.service;

import com.tcs.lms.catalogue.dto.request.CategoryRequest;
import com.tcs.lms.catalogue.dto.response.CategoryResponse;
import com.tcs.lms.catalogue.entity.Category;
import com.tcs.lms.catalogue.exception.BusinessRuleException;
import com.tcs.lms.catalogue.exception.ResourceNotFoundException;
import com.tcs.lms.catalogue.repository.BookRepository;
import com.tcs.lms.catalogue.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Category module (spec CAT-05).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return categoryRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) {
        return toResponse(require(id));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> searchByName(String name) {
        return categoryRepository.findByCategoryNameContainingIgnoreCase(name)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        Category saved = categoryRepository.save(
                Category.builder().categoryName(request.getCategoryName()).build());
        log.info("Created category id={} name={}", saved.getId(), saved.getCategoryName());
        return toResponse(saved);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = require(id);
        category.setCategoryName(request.getCategoryName());
        return toResponse(categoryRepository.save(category));
    }

    /** Soft delete; blocked if any (non-deleted) book references this category. */
    @Transactional
    public void delete(Long id) {
        Category category = require(id);
        if (bookRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(HttpStatus.CONFLICT,
                    "Category has books and cannot be deleted");
        }
        category.setDeletedAt(Instant.now());
        categoryRepository.save(category);
        log.info("Soft-deleted category id={}", id);
    }

    // --- internal helpers used by BookService ---

    /** Resolve a category by name, creating it if absent (spec: "category resolution"). */
    @Transactional
    public Category resolveOrCreate(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            return null;
        }
        return categoryRepository.findByCategoryNameIgnoreCase(categoryName.trim())
                .orElseGet(() -> categoryRepository.save(
                        Category.builder().categoryName(categoryName.trim()).build()));
    }

    public CategoryResponse toResponse(Category c) {
        if (c == null) {
            return null;
        }
        return CategoryResponse.builder().id(c.getId()).categoryName(c.getCategoryName()).build();
    }

    private Category require(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
}

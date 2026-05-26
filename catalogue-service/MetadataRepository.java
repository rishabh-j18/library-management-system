package com.tcs.lms.catalogue.repository;

import com.tcs.lms.catalogue.entity.Metadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MetadataRepository extends JpaRepository<Metadata, Long> {
    Optional<Metadata> findByBookId(Long bookId);
}

package com.tcs.lms.issuance.client;

import com.tcs.lms.issuance.dto.request.CopyUpdateRequest;
import com.tcs.lms.issuance.dto.response.CopyDto;
import com.tcs.lms.issuance.dto.response.ExistsDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * Declarative client for the Catalogue Service over {@code lb://catalogue-service}
 * (spec Section 7). Used to verify copy availability and flip copy status.
 */
@FeignClient(name = "catalogue-service")
public interface CatalogueClient {

    /** Read a copy to verify it is AVAILABLE before issue (spec ISS-01). */
    @GetMapping("/api/copies/{id}")
    CopyDto getCopy(@PathVariable("id") Long id);

    /** Flip copy status (e.g. to ISSUED on issue) via the Catalogue copy update. */
    @PutMapping("/api/copies")
    CopyDto updateCopy(@RequestBody CopyUpdateRequest request);

    /** Mark a copy returned (status -> AVAILABLE) on return (spec ISS-02). */
    @PostMapping("/api/copies/return/{copyId}")
    CopyDto returnCopy(@PathVariable("copyId") Long copyId);

    /** Lightweight book existence check (spec CAT-01). */
    @GetMapping("/api/books/exists/{id}")
    ExistsDto bookExists(@PathVariable("id") Long id);
}

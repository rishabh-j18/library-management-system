package com.tcs.lms.analytics.client;

import com.tcs.lms.analytics.dto.external.CategoryDto;
import com.tcs.lms.analytics.dto.external.InventoryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Nightly-pull client for the Catalogue Service over {@code lb://catalogue-service}
 * (spec Section 7). Provides inventory counts (AN-06) and category names (AN-04).
 */
@FeignClient(name = "catalogue-service")
public interface CatalogueClient {

    @GetMapping("/api/inventory")
    List<InventoryDto> getAllInventory();

    @GetMapping("/api/category")
    List<CategoryDto> getAllCategories();
}

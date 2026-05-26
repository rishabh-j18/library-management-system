package com.tcs.lms.catalogue.controller;

import com.tcs.lms.catalogue.dto.response.InstanceResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Load-balancer demo endpoint (spec CAT-08 / F-15).
 *
 * <p>Returns the port and Eureka instance id of whichever instance served the
 * request. Calling it repeatedly through the Gateway's
 * {@code lb://catalogue-service} should alternate between :8081 and :8082,
 * proving round-robin client-side load balancing.</p>
 */
@RestController
@RequestMapping("/api/catalogue")
@RequiredArgsConstructor
@Tag(name = "Catalogue (Infra)", description = "Load-balancer demonstration endpoint")
public class InstanceController {

    private final Environment environment;

    @Value("${eureka.instance.instance-id:unknown}")
    private String instanceId;

    @GetMapping("/instance")
    @Operation(summary = "Which instance answered?", description = "Returns {port, instanceId} to demonstrate load balancing.")
    public ResponseEntity<InstanceResponse> instance() {
        String port = environment.getProperty("server.port", "unknown");
        return ResponseEntity.ok(InstanceResponse.builder()
                .port(port)
                .instanceId(instanceId)
                .build());
    }
}

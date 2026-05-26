package com.tcs.lms.catalogue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Response for GET /api/catalogue/instance (spec CAT-08): {port, instanceId}. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstanceResponse {
    private String port;
    private String instanceId;
}

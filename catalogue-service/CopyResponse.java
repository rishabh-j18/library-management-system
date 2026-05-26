package com.tcs.lms.catalogue.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CopyResponse {
    private Long id;
    private Long bookId;
    private String rackNo;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;
}

package com.tcs.lms.analytics.dto.response;

import lombok.*;

/** Generic { "message": "..." } response. */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MessageResponse {
    private String message;
}

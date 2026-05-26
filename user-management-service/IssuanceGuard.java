package com.tcs.lms.usermanagement.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Guard for the USR-05 rule: a user cannot be soft-deleted while they have books
 * issued under their staffId ("409 User has active issue records").
 *
 * <p><strong>Integration seam.</strong> Determining whether a staff member has
 * active issues requires the Issuance Service
 * ({@code GET /api/issue/member/{staffId}}), which is a separate service. To
 * avoid a fake/hard-coded check, this guard is explicit about its behaviour:</p>
 *
 * <ul>
 *   <li>By default ({@code usermgmt.issuance-check.enabled=false}) it logs a
 *       warning and returns {@code false} (allow delete). This keeps User
 *       Management runnable standalone before Issuance exists.</li>
 *   <li>When Issuance is available, set {@code usermgmt.issuance-check.enabled=true}
 *       and wire a Feign client to {@code lb://issuance-service} here. The method
 *       body then performs the real check.</li>
 * </ul>
 *
 * <p>This is the correct dependency direction (User Management -> Issuance is a
 * read-only existence check) and is isolated so the rest of the service is
 * unaffected when the real call is added.</p>
 */
@Slf4j
@Component
public class IssuanceGuard {

    @Value("${usermgmt.issuance-check.enabled:false}")
    private boolean issuanceCheckEnabled;

    /**
     * @param staffId the staff member being deleted
     * @return true if the staff member has active (open) issue records
     */
    public boolean hasActiveIssues(String staffId) {
        if (!issuanceCheckEnabled) {
            log.warn("Issuance check is DISABLED (usermgmt.issuance-check.enabled=false). "
                    + "Allowing delete of staffId={} without verifying active issues. "
                    + "Enable and wire the Issuance Feign client once Issuance Service is available.",
                    staffId);
            return false;
        }
        // When enabled, replace this with a Feign call to:
        //   GET lb://issuance-service/api/issue/member/{staffId}
        // returning true if the resulting list is non-empty.
        log.error("Issuance check enabled but no Issuance client wired; failing safe (blocking delete) "
                + "for staffId={}", staffId);
        // Fail safe: if we were told to check but cannot, do not allow data loss.
        return true;
    }
}

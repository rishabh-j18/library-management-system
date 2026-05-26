package com.tcs.lms.catalogue.entity;

/**
 * Status of an individual physical copy (spec Section 5.4 CopyStatus enum,
 * Section 4.3 CAT-04 transitions).
 *
 * <pre>
 *   AVAILABLE -> ISSUED     (Issuance Service call on issue)
 *   ISSUED    -> AVAILABLE  (Issuance Service call on return)
 *   ISSUED    -> LOST       (Librarian marks lost)
 *   AVAILABLE -> DAMAGED    (Librarian marks damaged)
 *   DAMAGED   -> AVAILABLE  (Admin repair override)
 * </pre>
 */
public enum CopyStatus {
    AVAILABLE,
    ISSUED,
    LOST,
    DAMAGED
}

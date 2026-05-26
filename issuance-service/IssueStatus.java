package com.tcs.lms.issuance.entity;

/**
 * Issue record status (spec Section 5.4 IssueStatus enum).
 *  - ISSUED   : currently out on loan
 *  - RETURNED : returned (final state)
 *  - OVERDUE  : issued and past due date (derived; may be persisted on sweep)
 */
public enum IssueStatus {
    ISSUED,
    RETURNED,
    OVERDUE
}

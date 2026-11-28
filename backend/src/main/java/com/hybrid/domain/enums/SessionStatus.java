package com.hybrid.domain.enums;

/**
 * Completion state of a scheduled training session.
 */
public enum SessionStatus {
    /** Session is planned and has not yet been completed. */
    PLANNED,
    /** Session was completed. */
    COMPLETED,
    /** Session was intentionally skipped. */
    SKIPPED
}

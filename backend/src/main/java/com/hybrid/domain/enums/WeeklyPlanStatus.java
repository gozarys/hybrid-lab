package com.hybrid.domain.enums;

/**
 * Lifecycle state of a weekly training plan.
 */
public enum WeeklyPlanStatus {
    /** Plan is being prepared and can still be adjusted. */
    DRAFT,
    /** Plan is active for its scheduled week. */
    ACTIVE,
    /** Plan's week is complete. */
    COMPLETED
}

package com.cardchess.model.status;

/**
 * Structural duration-refresh policies for status-effect definitions.
 */
public enum DurationRefreshRule {
    /** Reset duration to the definition's configured duration. */
    RESET,
    /** Extend the remaining duration. */
    EXTEND,
    /** Keep the longer of the existing and new durations. */
    KEEP_LONGER,
    /** Leave the existing duration unchanged. */
    NO_CHANGE
}

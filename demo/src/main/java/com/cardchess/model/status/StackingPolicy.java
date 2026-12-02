package com.cardchess.model.status;

/**
 * Structural stacking-policy values for status-effect definitions.
 */
public enum StackingPolicy {
    /** Repeated applications increase the stack count. */
    STACK_COUNT,
    /** Repeated applications remain independent instances. */
    INDEPENDENT
}

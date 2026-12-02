package com.cardchess.model.targeting;

/**
 * Structural target-selection patterns.
 */
public enum TargetSelectionPattern {
    /** No target is selected. */
    NONE,
    /** One target is selected. */
    SINGLE_TARGET,
    /** All matching targets are selected. */
    ALL_MATCHING_TARGETS,
    /** All matching targets except the source are selected. */
    ALL_OTHER_MATCHING_TARGETS
}

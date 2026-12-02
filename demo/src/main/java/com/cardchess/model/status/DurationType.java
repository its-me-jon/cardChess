package com.cardchess.model.status;

/**
 * Structural duration categories for status-effect definitions.
 */
public enum DurationType {
    /** The effect lasts for a number of turns. */
    TURN_COUNT,
    /** The effect does not expire by turn count. */
    PERMANENT
}

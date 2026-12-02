package com.cardchess.model.abilities;

/**
 * Structural activation categories for ability definitions.
 */
public enum ActivationType {
    /** An ability that is continuously active. */
    PASSIVE,
    /** An ability activated directly by a player. */
    MANUAL,
    /** An ability associated with a configured trigger. */
    TRIGGERED
}

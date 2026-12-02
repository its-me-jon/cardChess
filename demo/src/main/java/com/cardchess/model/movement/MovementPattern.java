package com.cardchess.model.movement;

/**
 * Structural movement pattern values used by unit definitions.
 */
public enum MovementPattern {
    /** Movement along any of the eight straight directions. */
    BASIC,
    /** Movement along diagonal directions. */
    DIAGONAL,
    /** Movement along rows. */
    HORIZONTAL,
    /** Movement along columns. */
    VERTICAL,
    /** Movement to any unoccupied square within a radius. */
    RADIUS
}

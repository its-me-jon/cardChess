package com.cardchess.model.targeting;

/**
 * Structural target categories.
 */
public enum TargetSpecification {
    /** The player associated with the effect source. */
    SOURCE_PLAYER,
    /** An enemy player. */
    ENEMY_PLAYER,
    /** The unit associated with the effect source. */
    SOURCE_UNIT,
    /** A unit. */
    UNIT,
    /** A unit matching a configured type identifier. */
    UNIT_OF_TYPE,
    /** An allied unit. */
    ALLY_UNIT,
    /** An enemy unit. */
    ENEMY_UNIT
}

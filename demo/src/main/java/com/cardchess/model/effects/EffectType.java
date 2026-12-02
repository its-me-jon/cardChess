package com.cardchess.model.effects;

/**
 * Structural effect categories used by effect definitions.
 */
public enum EffectType {
    /** An effect that deals damage. */
    DAMAGE,
    /** An effect that restores health. */
    HEAL,
    /** An effect that draws cards. */
    DRAW_CARD,
    /** An effect that discards cards. */
    DISCARD_CARD,
    /** An effect that applies a status-effect definition. */
    APPLY_STATUS_EFFECT
}

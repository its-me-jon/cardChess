package com.cardchess.model.actions;

/**
 * Action categories referenced by structural action-restriction definitions.
 */
public enum ActionType {
    /** Move a unit. */
    MOVE,
    /** Play a card. */
    PLAY_CARD,
    /** Use an attack. */
    ATTACK,
    /** Use a skill. */
    USE_SKILL,
    /** Use an ability. */
    USE_ABILITY
}

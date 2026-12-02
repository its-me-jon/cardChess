package com.cardchess.model.events;

/**
 * Event categories referenced by structural ability-trigger definitions.
 */
public enum GameEventType {
    /** A unit was damaged. */
    UNIT_DAMAGED,
    /** A unit died. */
    UNIT_DIED,
    /** A card was played. */
    CARD_PLAYED,
    /** A card was drawn. */
    CARD_DRAWN,
    /** A turn started. */
    TURN_STARTED,
    /** A status effect expired. */
    STATUS_EFFECT_EXPIRED
}

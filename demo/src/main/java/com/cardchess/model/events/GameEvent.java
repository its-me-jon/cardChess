package com.cardchess.model.events;

/**
 * An event published during game processing.
 */
public interface GameEvent {
    /**
     * Returns this event's category.
     *
     * @return the event type
     */
    GameEventType getType();
}

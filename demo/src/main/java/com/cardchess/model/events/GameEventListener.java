package com.cardchess.model.events;

/**
 * Receives events from a {@link GameEventDispatcher}.
 */
@FunctionalInterface
public interface GameEventListener {
    /**
     * Handles an event.
     *
     * @param event the event being dispatched
     */
    void onEvent(GameEvent event);
}

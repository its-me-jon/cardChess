package com.cardchess.model.events;

import com.cardchess.model.Player;

/**
 * An event describing the start of a player's turn.
 */
public final class TurnStartedEvent implements GameEvent {
    private final Player player;
    private final int turnNumber;

    /**
     * Creates a turn-started event.
     *
     * @param player the player whose turn started
     * @param turnNumber the turn number
     * @throws IllegalArgumentException if the player is null
     */
    public TurnStartedEvent(Player player, int turnNumber) {
        if (player == null) {
            throw new IllegalArgumentException("Player must not be null.");
        }
        this.player = player;
        this.turnNumber = turnNumber;
    }

    /**
     * Returns the player whose turn started.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Returns the turn number.
     *
     * @return the turn number
     */
    public int getTurnNumber() {
        return turnNumber;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameEventType getType() {
        return GameEventType.TURN_STARTED;
    }
}

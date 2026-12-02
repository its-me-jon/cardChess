package com.cardchess.model;

/**
 * The current terminal or ongoing outcome of a game.
 */
public enum GameOutcome {
    /** The game has not reached a terminal result. */
    IN_PROGRESS,
    /** One player has won the game. */
    PLAYER_WON,
    /** The game ended without a winner. */
    DRAW
}

package com.cardchess.model;

/**
 * Immutable outcome of a game.
 *
 * <p>A winner is present exactly when the outcome is {@link GameOutcome#PLAYER_WON}.</p>
 */
public final class GameResult {
    private final GameOutcome outcome;
    private final Player winner;

    /**
     * Creates a result with a winner only for a player victory.
     *
     * @param outcome the game outcome
     * @param winner the winning player, or {@code null} for non-victory outcomes
     * @throws IllegalArgumentException if the outcome is null or the outcome
     *     and winner are inconsistent
     */
    public GameResult(GameOutcome outcome, Player winner) {
        if (outcome == null) {
            throw new IllegalArgumentException("Outcome must not be null.");
        }
        this.outcome = outcome;
        if ((outcome == GameOutcome.PLAYER_WON) != (winner != null)) {
            throw new IllegalArgumentException("Only a player victory may have a winner.");
        }
        this.winner = winner;
    }

    /**
     * Returns the outcome represented by this result.
     *
     * @return the outcome
     */
    public GameOutcome getOutcome() {
        return outcome;
    }

    /**
     * Returns the winner, if this result represents a player victory.
     *
     * @return the winning player, or {@code null}
     */
    public Player getWinner() {
        return winner;
    }
}

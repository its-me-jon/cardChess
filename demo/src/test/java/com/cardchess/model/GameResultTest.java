package com.cardchess.model;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameResultTest {
    @Test
    void allowsWinnerOnlyForPlayerVictory() {
        Player winner = TestFixtures.player(BoardSide.NORTH);

        GameResult victory = new GameResult(GameOutcome.PLAYER_WON, winner);
        GameResult draw = new GameResult(GameOutcome.DRAW, null);
        GameResult ongoing = new GameResult(GameOutcome.IN_PROGRESS, null);

        assertSame(winner, victory.getWinner());
        assertEquals(GameOutcome.PLAYER_WON, victory.getOutcome());
        assertNull(draw.getWinner());
        assertNull(ongoing.getWinner());
    }

    @Test
    void rejectsInconsistentOutcomeAndWinnerPairs() {
        Player player = TestFixtures.player(BoardSide.SOUTH);

        assertThrows(IllegalArgumentException.class, () -> new GameResult(null, null));
        assertThrows(IllegalArgumentException.class, () -> new GameResult(GameOutcome.PLAYER_WON, null));
        assertThrows(IllegalArgumentException.class, () -> new GameResult(GameOutcome.DRAW, player));
        assertThrows(IllegalArgumentException.class, () -> new GameResult(GameOutcome.IN_PROGRESS, player));
    }
}

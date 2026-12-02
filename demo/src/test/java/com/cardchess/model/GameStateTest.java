package com.cardchess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class GameStateTest {
    @Test
    void initializesAStandardGameWithStartingPlayerAndInitialResult() {
        Board board = new Board(9, 9);
        Player north = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player south = TestFixtures.readyPlayer(BoardSide.SOUTH);
        GameState state = new GameState(board, List.of(north, south), south);

        assertSame(board, state.getBoard());
        assertEquals(List.of(north, south), state.getPlayers());
        assertSame(south, state.getCurrentPlayer());
        assertEquals(1, state.getTurnNumber());
        assertEquals(GameOutcome.IN_PROGRESS, state.getResult().getOutcome());
        assertNull(state.getResult().getWinner());
        assertThrows(UnsupportedOperationException.class, () -> state.getPlayers().clear());
    }

    @Test
    void rejectsWrongBoardDimensionsAndInvalidPlayerCounts() {
        Player north = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player south = TestFixtures.readyPlayer(BoardSide.SOUTH);
        Player east = TestFixtures.readyPlayer(BoardSide.EAST);
        Player west = TestFixtures.readyPlayer(BoardSide.WEST);

        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(8, 9), List.of(north, south), north));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), List.of(north), north));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), List.of(north, south, east, west, north), north));
    }

    @Test
    void acceptsFourPlayersOnDistinctSides() {
        Player north = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player east = TestFixtures.readyPlayer(BoardSide.EAST);
        Player south = TestFixtures.readyPlayer(BoardSide.SOUTH);
        Player west = TestFixtures.readyPlayer(BoardSide.WEST);

        assertEquals(4, new GameState(
                new Board(9, 9), List.of(north, east, south, west), north).getPlayers().size());
    }

    @Test
    void rejectsDuplicatePlayersAndUnassignedPlayerUnits() {
        Player ready = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player unready = TestFixtures.player(BoardSide.SOUTH);

        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), List.of(ready, ready), ready));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), List.of(ready, unready), ready));
    }

    @Test
    void requiresStartingPlayerMembershipAndValidBoardSides() {
        Player north = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player south = TestFixtures.readyPlayer(BoardSide.SOUTH);
        Player east = TestFixtures.readyPlayer(BoardSide.EAST);
        Player outside = TestFixtures.readyPlayer(BoardSide.WEST);

        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), List.of(north, south), outside));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9),
                        List.of(north, TestFixtures.readyPlayer(BoardSide.EAST)), north));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9),
                        List.of(north, south, TestFixtures.readyPlayer(BoardSide.SOUTH)), north));
        assertEquals(3, new GameState(new Board(9, 9), List.of(north, south, east), north)
                .getPlayers().size());
    }

    @Test
    void rejectsNullBoardPlayersAndStartingPlayer() {
        Player north = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player south = TestFixtures.readyPlayer(BoardSide.SOUTH);

        assertThrows(IllegalArgumentException.class,
                () -> new GameState(null, List.of(north, south), north));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), null, north));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), List.of(north, south), null));
        assertThrows(IllegalArgumentException.class,
                () -> new GameState(new Board(9, 9), java.util.Arrays.asList(north, null), north));
    }
}

package com.cardchess.model;

import com.cardchess.model.units.UnitInstance;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Initial core state of a running game.
 *
 * <p>The player list is exposed read-only. The referenced board and players
 * remain mutable domain objects. Turn advancement and result transitions are
 * managed by the future GameController implementation.</p>
 */
public final class GameState {
    private final Board board;
    private final List<Player> players;
    private final Player currentPlayer;
    private final int turnNumber;
    private final GameResult result;

    /**
     * Creates the initial state for a standard game.
     *
     * @param board the 9-by-9 game board
     * @param players the two to four players
     * @param startingPlayer the player to act first
     * @throws IllegalArgumentException if the board, players, player units,
     *     sides, or starting player do not satisfy game setup constraints
     */
    public GameState(Board board, List<Player> players, Player startingPlayer) {
        if (board == null) {
            throw new IllegalArgumentException("Board must not be null.");
        }
        this.board = board;
        if (board.getRows() != 9 || board.getColumns() != 9) {
            throw new IllegalArgumentException("A game requires a 9x9 board.");
        }
        if (players == null || players.size() < 2 || players.size() > 4) {
            throw new IllegalArgumentException("A game requires two to four players.");
        }

        List<Player> playerCopy = new ArrayList<>(players.size());
        for (Player player : players) {
            if (player == null) {
                throw new IllegalArgumentException("Players must not contain null.");
            }
            if (containsIdentity(playerCopy, player)) {
                throw new IllegalArgumentException("Player instances must be distinct.");
            }
            if (player.getPlayerUnit() == null) {
                throw new IllegalArgumentException("Every player must have an assigned Player Unit.");
            }
            playerCopy.add(player);
        }
        validateBoardSides(playerCopy);
        if (startingPlayer == null || !containsIdentity(playerCopy, startingPlayer)) {
            throw new IllegalArgumentException("Starting player must be one of the game players.");
        }

        this.players = List.copyOf(playerCopy);
        this.currentPlayer = startingPlayer;
        this.turnNumber = 1;
        this.result = new GameResult(GameOutcome.IN_PROGRESS, null);
    }

    /**
     * Returns the game board.
     *
     * @return the board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Returns the game players as an immutable list.
     *
     * @return the players
     */
    public List<Player> getPlayers() {
        return players;
    }

    /**
     * Returns the player selected to start the game.
     *
     * @return the current player
     */
    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Returns the initial turn number.
     *
     * @return the turn number, initially one
     */
    public int getTurnNumber() {
        return turnNumber;
    }

    /**
     * Returns the initial game result.
     *
     * @return an in-progress result with no winner
     */
    public GameResult getResult() {
        return result;
    }

    private static void validateBoardSides(List<Player> players) {
        EnumSet<BoardSide> sides = EnumSet.noneOf(BoardSide.class);
        for (Player player : players) {
            if (!sides.add(player.getBoardSide())) {
                throw new IllegalArgumentException("Players must have distinct board sides.");
            }
        }
        if (players.size() == 2) {
            BoardSide first = players.get(0).getBoardSide();
            BoardSide second = players.get(1).getBoardSide();
            boolean opposite = (first == BoardSide.NORTH && second == BoardSide.SOUTH)
                    || (first == BoardSide.SOUTH && second == BoardSide.NORTH)
                    || (first == BoardSide.EAST && second == BoardSide.WEST)
                    || (first == BoardSide.WEST && second == BoardSide.EAST);
            if (!opposite) {
                throw new IllegalArgumentException("Two players must use opposite board sides.");
            }
        }
    }

    private static boolean containsIdentity(List<Player> players, Player candidate) {
        for (Player player : players) {
            if (player == candidate) {
                return true;
            }
        }
        return false;
    }
}

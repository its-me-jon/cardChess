package com.cardchess.model.actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.Board;
import com.cardchess.model.BoardSide;
import com.cardchess.model.GameResult;
import com.cardchess.model.GameState;
import com.cardchess.model.Player;
import com.cardchess.model.Position;
import com.cardchess.model.TestFixtures;
import com.cardchess.model.units.UnitInstance;
import java.util.List;
import org.junit.jupiter.api.Test;

class ActionValidatorTest {
    @Test
    void allowsTheLivingCurrentPlayerToEndTheirTurnWithNoErrors() {
        Player currentPlayer = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player otherPlayer = TestFixtures.readyPlayer(BoardSide.SOUTH);
        GameState gameState = gameState(currentPlayer, otherPlayer);

        ActionValidationResult result = new ActionValidator().validate(
                new EndTurnAction(), currentPlayer, gameState);

        assertTrue(currentPlayer.getPlayerUnit().isAlive());
        assertTrue(result.isValid());
        assertTrue(result.getErrors().isEmpty());
    }

    @Test
    void rejectsANonCurrentPlayerWithAnError() {
        Player currentPlayer = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player otherPlayer = TestFixtures.readyPlayer(BoardSide.SOUTH);
        GameState gameState = gameState(currentPlayer, otherPlayer);

        ActionValidationResult result = new ActionValidator().validate(
                new EndTurnAction(), otherPlayer, gameState);

        assertFalse(result.isValid());
        assertFalse(result.getErrors().isEmpty());
        assertTrue(result.getErrors().stream()
                .allMatch(error -> error != null && !error.isBlank()));
    }

    @Test
    void returnsAnImmutableErrorListForInvalidValidation() {
        Player currentPlayer = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player otherPlayer = TestFixtures.readyPlayer(BoardSide.SOUTH);
        ActionValidationResult result = new ActionValidator().validate(
                new EndTurnAction(), otherPlayer, gameState(currentPlayer, otherPlayer));

        assertThrows(UnsupportedOperationException.class,
                () -> result.getErrors().add("external mutation"));
    }

    @Test
    void rejectsNullArguments() {
        Player currentPlayer = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player otherPlayer = TestFixtures.readyPlayer(BoardSide.SOUTH);
        GameState gameState = gameState(currentPlayer, otherPlayer);
        ActionValidator validator = new ActionValidator();
        EndTurnAction action = new EndTurnAction();

        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(null, currentPlayer, gameState));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(action, null, gameState));
        assertThrows(IllegalArgumentException.class,
                () -> validator.validate(action, currentPlayer, null));
    }

    @Test
    void validationDoesNotMutateTheGameState() {
        Player currentPlayer = TestFixtures.readyPlayer(BoardSide.NORTH);
        Player otherPlayer = TestFixtures.readyPlayer(BoardSide.SOUTH);
        Board board = new Board(9, 9);
        UnitInstance playerUnit = currentPlayer.getPlayerUnit();
        Position position = new Position(1, 4);
        board.placeUnit(playerUnit, position);
        GameState gameState = new GameState(board, List.of(currentPlayer, otherPlayer), currentPlayer);

        List<Player> playersBefore = gameState.getPlayers();
        GameResult resultBefore = gameState.getResult();
        UnitInstance occupantBefore = board.getUnitAt(position);

        new ActionValidator().validate(new EndTurnAction(), currentPlayer, gameState);
        new ActionValidator().validate(new EndTurnAction(), otherPlayer, gameState);

        assertSame(board, gameState.getBoard());
        assertEquals(playersBefore, gameState.getPlayers());
        assertSame(currentPlayer, gameState.getCurrentPlayer());
        assertEquals(1, gameState.getTurnNumber());
        assertSame(resultBefore, gameState.getResult());
        assertSame(occupantBefore, board.getUnitAt(position));
        assertEquals(position, playerUnit.getPosition());
    }

    private static GameState gameState(Player currentPlayer, Player otherPlayer) {
        return new GameState(
                new Board(9, 9),
                List.of(currentPlayer, otherPlayer),
                currentPlayer);
    }
}

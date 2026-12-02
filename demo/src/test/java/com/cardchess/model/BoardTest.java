package com.cardchess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.units.UnitInstance;
import org.junit.jupiter.api.Test;

class BoardTest {
    @Test
    void requiresPositiveDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Board(0, 9));
        assertThrows(IllegalArgumentException.class, () -> new Board(9, -1));
    }

    @Test
    void placesUnitsAndSynchronizesPosition() {
        Board board = new Board(3, 4);
        Player owner = TestFixtures.player(BoardSide.NORTH);
        UnitInstance unit = TestFixtures.unit(owner, "unit-1");
        Position position = new Position(0, 0);

        board.placeUnit(unit, position);

        assertSame(unit, board.getUnitAt(position));
        assertTrue(board.containsUnit(unit));
        assertEquals(position, unit.getPosition());
        assertTrue(board.isWithinBounds(new Position(2, 3)));
        assertFalse(board.isWithinBounds(new Position(3, 0)));
        assertEquals(3, board.getRows());
        assertEquals(4, board.getColumns());
    }

    @Test
    void rejectsOccupiedOrAlreadyPlacedUnitsWithoutReplacingOccupants() {
        Board board = new Board(3, 3);
        Player owner = TestFixtures.player(BoardSide.NORTH);
        UnitInstance first = TestFixtures.unit(owner, "first");
        UnitInstance second = TestFixtures.unit(owner, "second");
        Position occupied = new Position(1, 1);
        Position other = new Position(2, 2);
        board.placeUnit(first, occupied);

        assertThrows(IllegalStateException.class, () -> board.placeUnit(second, occupied));
        assertThrows(IllegalStateException.class, () -> board.placeUnit(first, other));

        assertSame(first, board.getUnitAt(occupied));
        assertNull(board.getUnitAt(other));
        assertEquals(occupied, first.getPosition());
        assertNull(second.getPosition());
    }

    @Test
    void movesUnitsAndKeepsOccupancyAndPositionSynchronized() {
        Board board = new Board(3, 3);
        UnitInstance unit = TestFixtures.unit(TestFixtures.player(BoardSide.NORTH), "moving");
        Position from = new Position(0, 1);
        Position to = new Position(2, 1);
        board.placeUnit(unit, from);

        assertTrue(board.moveUnit(from, to));

        assertNull(board.getUnitAt(from));
        assertSame(unit, board.getUnitAt(to));
        assertEquals(to, unit.getPosition());
    }

    @Test
    void unitPositionMethodsCannotBypassBoardOccupancy() {
        Board board = new Board(3, 3);
        UnitInstance unit = TestFixtures.unit(TestFixtures.player(BoardSide.NORTH), "managed");
        Position from = new Position(0, 0);
        Position to = new Position(1, 1);
        board.placeUnit(unit, from);

        assertThrows(IllegalStateException.class, () -> unit.moveTo(to));
        assertThrows(IllegalStateException.class, unit::removeFromBoard);
        assertSame(unit, board.getUnitAt(from));
        assertNull(board.getUnitAt(to));
        assertEquals(from, unit.getPosition());

        assertTrue(board.moveUnit(from, to));
        assertEquals(to, unit.getPosition());
        assertSame(unit, board.removeUnit(to));
        assertNull(unit.getPosition());
    }

    @Test
    void failedMovesLeaveTheBoardUnchanged() {
        Board board = new Board(3, 3);
        Player owner = TestFixtures.player(BoardSide.NORTH);
        UnitInstance first = TestFixtures.unit(owner, "first");
        UnitInstance second = TestFixtures.unit(owner, "second");
        Position from = new Position(0, 0);
        Position occupied = new Position(1, 1);
        board.placeUnit(first, from);
        board.placeUnit(second, occupied);

        assertFalse(board.moveUnit(new Position(2, 2), new Position(2, 1)));
        assertFalse(board.moveUnit(from, occupied));
        assertFalse(board.moveUnit(from, from));

        assertSame(first, board.getUnitAt(from));
        assertSame(second, board.getUnitAt(occupied));
        assertEquals(from, first.getPosition());
        assertEquals(occupied, second.getPosition());
    }

    @Test
    void removalClearsTheUnitPositionAndEmptyRemovalReturnsNull() {
        Board board = new Board(2, 2);
        UnitInstance unit = TestFixtures.unit(TestFixtures.player(BoardSide.NORTH), "remove");
        Position position = new Position(1, 1);
        board.placeUnit(unit, position);

        assertSame(unit, board.removeUnit(position));

        assertNull(unit.getPosition());
        assertFalse(board.containsUnit(unit));
        assertNull(board.removeUnit(position));
    }

    @Test
    void removedUnitCanBePlacedOnTheBoardAgain() {
        Board board = new Board(2, 2);
        UnitInstance unit = TestFixtures.unit(TestFixtures.player(BoardSide.NORTH), "reusable");
        Position first = new Position(0, 0);
        Position second = new Position(1, 1);

        board.placeUnit(unit, first);
        assertSame(unit, board.removeUnit(first));
        assertNull(unit.getPosition());

        board.placeUnit(unit, second);

        assertSame(unit, board.getUnitAt(second));
        assertEquals(second, unit.getPosition());
    }

    @Test
    void rejectsNullAndOutOfBoundsPositionsForBoardOperations() {
        Board board = new Board(2, 2);
        UnitInstance detached = TestFixtures.unit(TestFixtures.player(BoardSide.NORTH), "out-of-bounds");

        assertThrows(IllegalArgumentException.class, () -> board.getUnitAt(null));
        assertThrows(IllegalArgumentException.class, () -> board.getUnitAt(new Position(2, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> board.moveUnit(new Position(0, 0), new Position(0, 2)));
        assertThrows(IllegalArgumentException.class, () -> board.isWithinBounds(null));
        assertThrows(IllegalArgumentException.class,
                () -> board.placeUnit(detached, new Position(2, 0)));
        assertNull(detached.getPosition());
        assertFalse(board.containsUnit(detached));
    }
}

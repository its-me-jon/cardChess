package com.cardchess.model;

import com.cardchess.model.units.UnitInstance;

/**
 * A rectangular, zero-based board that owns unit placement and position
 * synchronization.
 */
public final class Board {
    private final int rows;
    private final int columns;
    private final UnitInstance[][] units;

    /**
     * Creates a board with positive dimensions.
     *
     * @param rows number of rows
     * @param columns number of columns
     * @throws IllegalArgumentException if either dimension is not positive
     */
    public Board(int rows, int columns) {
        if (rows <= 0 || columns <= 0) {
            throw new IllegalArgumentException("Board dimensions must be positive.");
        }
        this.rows = rows;
        this.columns = columns;
        this.units = new UnitInstance[rows][columns];
    }

    /**
     * Places an off-board unit at an empty position.
     *
     * @param unit the unit to place
     * @param position the destination position
     * @throws IllegalArgumentException if an argument is {@code null} or the
     *     position is outside the board
     * @throws IllegalStateException if the position is occupied or the unit is
     *     already on a board
     */
    public void placeUnit(UnitInstance unit, Position position) {
        if (unit == null) {
            throw new IllegalArgumentException("Unit must not be null.");
        }
        requirePosition(position);
        if (units[position.row()][position.column()] != null) {
            throw new IllegalStateException("The destination is occupied.");
        }
        if (unit.getPosition() != null) {
            throw new IllegalStateException("The unit must be removed before it can be placed.");
        }
        units[position.row()][position.column()] = unit;
        unit.attachToBoard(this, position);
    }

    /**
     * Moves the unit at {@code from} to an empty {@code to} position.
     *
     * @param from the source position
     * @param to the destination position
     * @return {@code true} if the move succeeds; otherwise {@code false} when
     *     the source is empty, the destination is occupied, or both positions
     *     are equal
     * @throws IllegalArgumentException if either position is {@code null} or
     *     outside the board
     */
    public boolean moveUnit(Position from, Position to) {
        requirePosition(from);
        requirePosition(to);
        if (from.equals(to)) {
            return false;
        }

        UnitInstance unit = units[from.row()][from.column()];
        if (unit == null || units[to.row()][to.column()] != null) {
            return false;
        }

        units[from.row()][from.column()] = null;
        units[to.row()][to.column()] = unit;
        unit.moveTo(to);
        return true;
    }

    /**
     * Removes and returns the unit at a position, clearing its unit position.
     *
     * @param position the position to clear
     * @return the removed unit, or {@code null} if the position was empty
     * @throws IllegalArgumentException if the position is {@code null} or
     *     outside the board
     */
    public UnitInstance removeUnit(Position position) {
        requirePosition(position);
        UnitInstance removed = units[position.row()][position.column()];
        units[position.row()][position.column()] = null;
        if (removed != null) {
            removed.removeFromBoard();
        }
        return removed;
    }

    /**
     * Returns the unit occupying a position.
     *
     * @param position the position to inspect
     * @return the occupying unit, or {@code null} if the position is empty
     * @throws IllegalArgumentException if the position is {@code null} or
     *     outside the board
     */
    public UnitInstance getUnitAt(Position position) {
        requirePosition(position);
        return units[position.row()][position.column()];
    }

    /**
     * Checks whether this board contains the specified unit instance.
     *
     * @param unit the unit to find
     * @return {@code true} if the exact instance is on this board
     */
    public boolean containsUnit(UnitInstance unit) {
        if (unit == null) {
            return false;
        }
        for (UnitInstance[] row : units) {
            for (UnitInstance occupant : row) {
                if (occupant == unit) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Checks whether a non-null position is within this board's dimensions.
     *
     * @param position the position to check
     * @return {@code true} if the position is within the board
     * @throws IllegalArgumentException if the position is {@code null}
     */
    public boolean isWithinBounds(Position position) {
        if (position == null) {
            throw new IllegalArgumentException("Position must not be null.");
        }
        return position.row() < rows && position.column() < columns;
    }

    /**
     * Returns this board's row count.
     *
     * @return the row count
     */
    public int getRows() {
        return rows;
    }

    /**
     * Returns this board's column count.
     *
     * @return the column count
     */
    public int getColumns() {
        return columns;
    }

    private void requirePosition(Position position) {
        if (position == null || !isWithinBounds(position)) {
            throw new IllegalArgumentException("Position must be within the board.");
        }
    }
}

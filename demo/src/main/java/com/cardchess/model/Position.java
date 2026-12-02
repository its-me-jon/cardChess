package com.cardchess.model;

import com.cardchess.model.targeting.Targetable;

/**
 * A zero-based board coordinate, where row zero and column zero are at the
 * top-left of the board.
 *
 * @param row the zero-based row
 * @param column the zero-based column
 */
public record Position(int row, int column) implements Targetable {
    /**
     * Creates a non-negative board coordinate.
     *
     * @throws IllegalArgumentException if either coordinate is negative
     */
    public Position {
        if (row < 0 || column < 0) {
            throw new IllegalArgumentException("Position coordinates must be non-negative.");
        }
    }
}

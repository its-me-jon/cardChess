package com.cardchess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.targeting.Targetable;
import org.junit.jupiter.api.Test;

class PositionTest {
    @Test
    void acceptsZeroBasedCoordinatesAndComparesByValue() {
        Position origin = new Position(0, 0);

        assertEquals(new Position(0, 0), origin);
        assertNotEquals(new Position(0, 1), origin);
    }

    @Test
    void rejectsNegativeCoordinates() {
        assertThrows(IllegalArgumentException.class, () -> new Position(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> new Position(0, -1));
    }

    @Test
    void isATargetableValue() {
        assertTrue(new Position(0, 0) instanceof Targetable);
    }
}

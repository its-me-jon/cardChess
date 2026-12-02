package com.cardchess.model.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.BoardSide;
import com.cardchess.model.Player;
import com.cardchess.model.Position;
import com.cardchess.model.TestFixtures;
import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.targeting.Targetable;
import org.junit.jupiter.api.Test;

class UnitInstanceTest {
    @Test
    void startsOffBoardAtDefinitionMaximumHealth() {
        Player owner = TestFixtures.player(BoardSide.NORTH);
        UnitDefinition definition = TestFixtures.unitDefinition(17);
        UnitInstance unit = new UnitInstance("unit-17", owner, definition);

        assertEquals(17, unit.getHealth());
        assertTrue(unit.isAlive());
        assertNull(unit.getPosition());
        assertSame(owner, unit.getOwner());
        assertSame(definition, unit.getDefinition());
        assertEquals("unit-17", unit.getId());
    }

    @Test
    void detachedUnitsCannotBePositionedDirectly() {
        UnitInstance unit = TestFixtures.unit(TestFixtures.player(BoardSide.SOUTH), "unit");
        Position position = new Position(4, 5);

        assertNull(unit.getPosition());
        assertThrows(IllegalStateException.class, () -> unit.moveTo(position));
        assertNull(unit.getPosition());
        assertThrows(IllegalArgumentException.class, () -> unit.moveTo(null));
    }

    @Test
    void rejectsMissingConstructorReferences() {
        Player owner = TestFixtures.player(BoardSide.NORTH);
        UnitDefinition definition = TestFixtures.unitDefinition(10);

        assertThrows(IllegalArgumentException.class, () -> new UnitInstance(null, owner, definition));
        assertThrows(IllegalArgumentException.class, () -> new UnitInstance("id", null, definition));
        assertThrows(IllegalArgumentException.class, () -> new UnitInstance("id", owner, null));
    }

    @Test
    void unitIsAnEffectSourceAndTarget() {
        Player owner = TestFixtures.player(BoardSide.NORTH);
        UnitInstance unit = TestFixtures.unit(owner, "unit");

        assertSame(owner, ((EffectSource) unit).getSourcePlayer());
        assertTrue(unit instanceof Targetable);
    }
}

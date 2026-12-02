package com.cardchess.model.units;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cardchess.model.movement.MovementPattern;
import com.cardchess.model.movement.MovementRules;
import java.util.List;
import org.junit.jupiter.api.Test;

class UnitDefinitionTest {
    @Test
    void retainsDefinitionIdentityAndMaximumHealth() {
        UnitDefinition definition = new UnitDefinition(
                "definition-id",
                "unit.identifier",
                "Unit Name",
                12,
                true,
                List.of(),
                List.of(),
                null,
                new MovementRules(MovementPattern.BASIC, 2, false));

        assertEquals("definition-id", definition.getId());
        assertEquals("unit.identifier", definition.getIdentifier());
        assertEquals("Unit Name", definition.getDisplayName());
        assertEquals(12, definition.getMaxHealth());
        assertTrue(definition.isPlayerUnit());
    }

    @Test
    void rejectsMissingRequiredDefinitionData() {
        MovementRules movement = new MovementRules(MovementPattern.BASIC, 1, false);

        assertThrows(IllegalArgumentException.class, () -> new UnitDefinition(
                null, "identifier", "name", 10, false, List.of(), List.of(), null, movement));
        assertThrows(IllegalArgumentException.class, () -> new UnitDefinition(
                "id", "identifier", "name", 10, false, null, List.of(), null, movement));
        assertThrows(IllegalArgumentException.class, () -> new UnitDefinition(
                "id", "identifier", "name", 10, false, List.of(), List.of(), null, null));
    }
}

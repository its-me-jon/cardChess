package com.cardchess.model.cards;

import com.cardchess.model.units.UnitDefinition;

/**
 * A card definition that references a unit definition.
 */
public final class UnitCardDefinition extends CardDefinition {
    private final UnitDefinition unit;

    /**
     * Creates a unit card definition.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param unit the referenced unit definition
     * @throws IllegalArgumentException if the unit definition is null
     */
    public UnitCardDefinition(String id, String identifier, String displayName, UnitDefinition unit) {
        super(id, identifier, displayName);
        if (unit == null) {
            throw new IllegalArgumentException("Unit definition must not be null.");
        }
        this.unit = unit;
    }

    /**
     * Returns the referenced unit definition.
     *
     * @return the unit definition
     */
    public UnitDefinition getUnitDefinition() {
        return unit;
    }
}

package com.cardchess.model.events;

import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.units.UnitInstance;

/**
 * An event describing a unit's death.
 */
public final class UnitDiedEvent implements GameEvent {
    private final UnitInstance deadUnit;
    private final EffectSource killer;

    /**
     * Creates a unit-died event.
     *
     * @param deadUnit the unit that died
     * @param killer the source that killed the unit
     * @throws IllegalArgumentException if the dead unit or killer is null
     */
    public UnitDiedEvent(UnitInstance deadUnit, EffectSource killer) {
        if (deadUnit == null || killer == null) {
            throw new IllegalArgumentException("Dead unit and killer must not be null.");
        }
        this.deadUnit = deadUnit;
        this.killer = killer;
    }

    /**
     * Returns the unit that died.
     *
     * @return the dead unit
     */
    public UnitInstance getDeadUnit() {
        return deadUnit;
    }

    /**
     * Returns the source that killed the unit.
     *
     * @return the killer
     */
    public EffectSource getKiller() {
        return killer;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameEventType getType() {
        return GameEventType.UNIT_DIED;
    }
}

package com.cardchess.model.events;

import com.cardchess.model.effects.EffectSource;
import com.cardchess.model.units.UnitInstance;

/**
 * An event describing damage dealt to a unit.
 */
public final class UnitDamagedEvent implements GameEvent {
    private final UnitInstance damagedUnit;
    private final EffectSource source;
    private final int damageAmount;

    /**
     * Creates a unit-damaged event.
     *
     * @param damagedUnit the unit that was damaged
     * @param source the source of the damage
     * @param damageAmount the amount of damage
     * @throws IllegalArgumentException if the damaged unit or source is null
     */
    public UnitDamagedEvent(UnitInstance damagedUnit, EffectSource source, int damageAmount) {
        if (damagedUnit == null || source == null) {
            throw new IllegalArgumentException("Damaged unit and source must not be null.");
        }
        this.damagedUnit = damagedUnit;
        this.source = source;
        this.damageAmount = damageAmount;
    }

    /**
     * Returns the unit that was damaged.
     *
     * @return the damaged unit
     */
    public UnitInstance getDamagedUnit() {
        return damagedUnit;
    }

    /**
     * Returns the source of the damage.
     *
     * @return the damage source
     */
    public EffectSource getSource() {
        return source;
    }

    /**
     * Returns the amount of damage.
     *
     * @return the damage amount
     */
    public int getDamageAmount() {
        return damageAmount;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GameEventType getType() {
        return GameEventType.UNIT_DAMAGED;
    }
}

package com.cardchess.model.status;

/**
 * Structural runtime stat-modifier type.
 *
 * <p>Construction, access, and modifier aggregation are deferred.</p>
 */
public final class StatModifierInstance {
    private StatModifierDefinition definition;
    private StatusEffectInstance source;

    private StatModifierInstance() {
    }
}

package com.cardchess.model.status;

/**
 * Structural numeric modifier definition.
 *
 * <p>Modifier calculation is deferred.</p>
 */
public final class StatModifierDefinition implements StatusEffectBehaviorDefinition {
    private StatType stat;
    private double flatAmount;
    private double multiplier;

    private StatModifierDefinition() {
    }
}

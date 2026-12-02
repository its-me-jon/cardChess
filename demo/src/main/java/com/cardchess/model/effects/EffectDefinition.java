package com.cardchess.model.effects;

import com.cardchess.model.status.StatusEffectDefinition;
import com.cardchess.model.targeting.TargetSelectionRule;

/**
 * Structural data for a deferred effect implementation.
 *
 * <p>This stage stores effect references only; it does not execute them.</p>
 */
public final class EffectDefinition {
    private final EffectType type;
    private final StatusEffectDefinition statusEffect;
    private final TargetSelectionRule targetSelectionRule;
    private final int amount;

    /**
     * Creates effect definition data without executing or resolving it.
     *
     * @param type the effect category
     * @param statusEffect the optional status effect to reference
     * @param targetSelectionRule the target-selection rule
     * @param amount the configured amount
     * @throws IllegalArgumentException if the type or target rule is null
     */
    public EffectDefinition(
            EffectType type,
            StatusEffectDefinition statusEffect,
            TargetSelectionRule targetSelectionRule,
            int amount) {
        if (type == null || targetSelectionRule == null) {
            throw new IllegalArgumentException("Effect type and target rule must not be null.");
        }
        this.type = type;
        this.statusEffect = statusEffect;
        this.targetSelectionRule = targetSelectionRule;
        this.amount = amount;
    }

    /**
     * Returns the effect category.
     *
     * @return effect type
     */
    public EffectType getType() {
        return type;
    }

    /**
     * Returns the optional status-effect definition.
     *
     * @return status effect, or {@code null} if none is configured
     */
    public StatusEffectDefinition getStatusEffect() {
        return statusEffect;
    }

    /**
     * Returns the configured target-selection rule.
     *
     * @return target-selection rule
     */
    public TargetSelectionRule getTargetSelectionRule() {
        return targetSelectionRule;
    }

    /**
     * Returns the configured effect amount.
     *
     * @return effect amount
     */
    public int getAmount() {
        return amount;
    }
}

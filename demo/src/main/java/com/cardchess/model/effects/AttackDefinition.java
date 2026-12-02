package com.cardchess.model.effects;

import java.util.List;

/**
 * Structural attack data; attack execution is deferred.
 */
public abstract class AttackDefinition extends EffectSourceDefinition {
    private final int maxRange;
    private final boolean requiresLineOfSight;

    /**
     * Creates attack definition data.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param effects the referenced effects
     * @param maxRange the configured range
     * @param requiresLineOfSight whether line of sight is required
     */
    protected AttackDefinition(
            String id,
            String identifier,
            String displayName,
            List<EffectDefinition> effects,
            int maxRange,
            boolean requiresLineOfSight) {
        super(id, identifier, displayName, effects);
        this.maxRange = maxRange;
        this.requiresLineOfSight = requiresLineOfSight;
    }
}

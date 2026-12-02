package com.cardchess.model.effects;

import java.util.List;

/**
 * Concrete attack definition constructed from the published game-data dataset.
 */
public final class DataBackedAttackDefinition extends AttackDefinition {
    /**
     * Creates an attack definition backed by loaded data.
     *
     * @param id definition ID
     * @param identifier machine-readable identifier
     * @param displayName user-facing name
     * @param effects ordered effects
     * @param maxRange maximum attack range
     * @param requiresLineOfSight whether line of sight is required
     */
    public DataBackedAttackDefinition(
            String id,
            String identifier,
            String displayName,
            List<EffectDefinition> effects,
            int maxRange,
            boolean requiresLineOfSight) {
        super(id, identifier, displayName, effects, maxRange, requiresLineOfSight);
    }

    @Override
    public String generateDescription() {
        return getDisplayName();
    }
}

package com.cardchess.model.effects;

import java.util.List;

/**
 * Structural skill data; skill execution is deferred.
 */
public abstract class SkillDefinition extends EffectSourceDefinition {
    private final int maxRange;
    private final boolean requiresLineOfSight;

    /**
     * Creates skill definition data.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param effects the referenced effects
     * @param maxRange the configured range
     * @param requiresLineOfSight whether line of sight is required
     */
    protected SkillDefinition(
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

    /**
     * Returns the maximum skill range.
     *
     * @return maximum range
     */
    public int getMaxRange() {
        return maxRange;
    }

    /**
     * Indicates whether a skill requires line of sight.
     *
     * @return {@code true} when line of sight is required
     */
    public boolean requiresLineOfSight() {
        return requiresLineOfSight;
    }
}

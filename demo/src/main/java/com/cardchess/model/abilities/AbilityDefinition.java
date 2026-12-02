package com.cardchess.model.abilities;

import com.cardchess.model.effects.EffectDefinition;
import com.cardchess.model.effects.EffectSourceDefinition;
import java.util.List;

/**
 * Structural ability data; activation and trigger resolution are deferred.
 */
public abstract class AbilityDefinition extends EffectSourceDefinition {
    private final ActivationType activationType;
    private final List<AbilityTriggerDefinition> triggers;

    /**
     * Creates ability configuration data.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param effects the referenced effects
     * @param activationType the configured activation type
     * @param triggers the configured triggers
     * @throws IllegalArgumentException if the activation type, trigger list, or
     *     any trigger is null
     */
    protected AbilityDefinition(
            String id,
            String identifier,
            String displayName,
            List<EffectDefinition> effects,
            ActivationType activationType,
            List<AbilityTriggerDefinition> triggers) {
        super(id, identifier, displayName, effects);
        if (activationType == null || triggers == null || triggers.stream().anyMatch(value -> value == null)) {
            throw new IllegalArgumentException("Ability activation type and triggers must not be null.");
        }
        this.activationType = activationType;
        this.triggers = List.copyOf(triggers);
    }
}

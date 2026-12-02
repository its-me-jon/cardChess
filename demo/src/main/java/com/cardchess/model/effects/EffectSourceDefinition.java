package com.cardchess.model.effects;

import com.cardchess.model.GameDefinition;
import java.util.List;

/**
 * Shared data for definitions that can be sources of effects.
 *
 * <p>Description generation remains abstract until its behavior is designed;
 * this class does not execute effects.</p>
 */
public abstract class EffectSourceDefinition implements GameDefinition {
    private final String id;
    private final String identifier;
    private final String displayName;
    private final List<EffectDefinition> effects;

    /**
     * Creates effect-source definition data.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param effects the effects referenced by the definition
     * @throws IllegalArgumentException if a required value or effect is null
     */
    protected EffectSourceDefinition(
            String id, String identifier, String displayName, List<EffectDefinition> effects) {
        if (id == null || identifier == null || displayName == null || effects == null
                || effects.stream().anyMatch(effect -> effect == null)) {
            throw new IllegalArgumentException("Effect-source definition data must not be null.");
        }
        this.id = id;
        this.identifier = identifier;
        this.displayName = displayName;
        this.effects = List.copyOf(effects);
    }

    /**
     * Returns this definition's ID.
     *
     * @return the definition ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns this definition's machine-readable identifier.
     *
     * @return the identifier
     */
    @Override
    public String getIdentifier() {
        return identifier;
    }

    /**
     * Returns this definition's display name.
     *
     * @return the display name
     */
    @Override
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the effects configured for this source.
     *
     * @return an immutable effect list in definition order
     */
    public List<EffectDefinition> getEffects() {
        return effects;
    }

    /**
     * Generates a display description for this source definition.
     *
     * @return the generated description
     */
    public abstract String generateDescription();
}

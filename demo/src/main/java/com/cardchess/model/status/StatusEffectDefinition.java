package com.cardchess.model.status;

import com.cardchess.model.GameDefinition;
import java.util.List;

/**
 * Structural status-effect definition.
 *
 * <p>The existing no-argument structural construction is retained. Stacking,
 * duration, and behavior contracts are deferred.</p>
 */
public final class StatusEffectDefinition implements GameDefinition {
    private String id;
    private String identifier;
    private String displayName;
    private StackingPolicy stackingPolicy;
    private DurationType durationType;
    private Integer duration;
    private DurationRefreshRule durationRefreshRule;
    private List<StatusEffectBehaviorDefinition> behaviors;

    /**
     * Creates an unconfigured structural status-effect definition.
     */
    public StatusEffectDefinition() {
    }

    /**
     * Returns the definition ID.
     *
     * @return the definition ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Returns the machine-readable identifier.
     *
     * @return the identifier
     */
    @Override
    public String getIdentifier() {
        return identifier;
    }

    /**
     * Returns the display name.
     *
     * @return the display name
     */
    @Override
    public String getDisplayName() {
        return displayName;
    }
}

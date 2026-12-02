package com.cardchess.model.abilities;

import com.cardchess.model.events.GameEventType;
import java.util.List;

/**
 * Structural trigger configuration type.
 *
 * <p>The existing no-argument structural construction is retained;
 * configuration and condition evaluation are deferred.</p>
 */
public final class AbilityTriggerDefinition {
    private GameEventType eventType;
    private List<TriggerConditionDefinition> conditions;

    /**
     * Creates an unconfigured structural trigger.
     */
    public AbilityTriggerDefinition() {
    }
}

package com.cardchess.model.status;

import java.util.List;

/**
 * Contract for objects whose active status effects may supply stat modifiers.
 *
 * <p>Implementations are deferred until modifier instance access and
 * aggregation rules are defined.</p>
 */
public interface Modifiable {
    /**
     * Returns the active stat modifiers for this object.
     *
     * @return the active modifiers
     */
    List<StatModifierInstance> getActiveModifiers();
}

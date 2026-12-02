package com.cardchess.model.status;

import com.cardchess.model.actions.ActionType;

/**
 * Structural action-restriction behavior definition.
 *
 * <p>Restriction enforcement is deferred.</p>
 */
public final class ActionRestrictionDefinition implements StatusEffectBehaviorDefinition {
    private ActionType actionType;

    private ActionRestrictionDefinition() {
    }
}

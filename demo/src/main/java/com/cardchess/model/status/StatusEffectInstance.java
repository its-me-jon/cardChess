package com.cardchess.model.status;

import java.util.List;

/**
 * Structural status-effect instance type.
 *
 * <p>Construction, access, stacking, and lifecycle behavior are deferred.</p>
 */
public final class StatusEffectInstance {
    private int id;
    private StatusEffectDefinition definition;
    private int stackCount;
    private Integer remainingTurns;
    private List<StatModifierInstance> statModifiers;

    private StatusEffectInstance() {
    }
}

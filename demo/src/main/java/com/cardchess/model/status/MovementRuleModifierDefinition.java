package com.cardchess.model.status;

import com.cardchess.model.movement.MovementPattern;

/**
 * Structural movement-rule modifier definition.
 *
 * <p>Movement modifier calculation is deferred.</p>
 */
public final class MovementRuleModifierDefinition implements StatusEffectBehaviorDefinition {
    private MovementPattern movementPattern;
    private Integer movementDistanceReduction;
    private Boolean canJumpOverOccupiedSpaces;

    private MovementRuleModifierDefinition() {
    }
}

package com.cardchess.model.cards;

import com.cardchess.model.effects.AttackDefinition;

/**
 * A card definition that references an attack definition.
 */
public final class AttackCardDefinition extends CardDefinition {
    private final AttackDefinition attack;

    /**
     * Creates an attack card definition.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param attack the referenced attack definition
     * @throws IllegalArgumentException if the attack definition is null
     */
    public AttackCardDefinition(String id, String identifier, String displayName, AttackDefinition attack) {
        super(id, identifier, displayName);
        if (attack == null) {
            throw new IllegalArgumentException("Attack definition must not be null.");
        }
        this.attack = attack;
    }

    /**
     * Returns the referenced attack definition.
     *
     * @return the attack definition
     */
    public AttackDefinition getAttackDefinition() {
        return attack;
    }
}

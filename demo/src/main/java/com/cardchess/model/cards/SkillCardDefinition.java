package com.cardchess.model.cards;

import com.cardchess.model.effects.SkillDefinition;

/**
 * A card definition that references a skill definition.
 */
public final class SkillCardDefinition extends CardDefinition {
    private final SkillDefinition skill;

    /**
     * Creates a skill card definition.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param skill the referenced skill definition
     * @throws IllegalArgumentException if the skill definition is null
     */
    public SkillCardDefinition(String id, String identifier, String displayName, SkillDefinition skill) {
        super(id, identifier, displayName);
        if (skill == null) {
            throw new IllegalArgumentException("Skill definition must not be null.");
        }
        this.skill = skill;
    }

    /**
     * Returns the referenced skill definition.
     *
     * @return the skill definition
     */
    public SkillDefinition getSkillDefinition() {
        return skill;
    }
}

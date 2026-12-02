package com.cardchess.model.units;

import com.cardchess.model.GameDefinition;
import com.cardchess.model.abilities.AbilityDefinition;
import com.cardchess.model.effects.AttackDefinition;
import com.cardchess.model.effects.SkillDefinition;
import com.cardchess.model.movement.MovementRules;
import java.util.List;

/**
 * Reusable unit data used to create runtime unit instances.
 */
public final class UnitDefinition implements GameDefinition {
    private final String id;
    private final String identifier;
    private final String displayName;
    private final int maxHealth;
    private final boolean isPlayerUnit;
    private final List<AttackDefinition> attacks;
    private final List<SkillDefinition> skills;
    private final AbilityDefinition ability;
    private final MovementRules movementRules;

    /**
     * Creates a unit definition and copies its attack and skill collections.
     *
     * @param id the definition ID
     * @param identifier the machine-readable identifier
     * @param displayName the user-facing name
     * @param maxHealth the unit's maximum health
     * @param isPlayerUnit whether this definition is the player leader unit
     * @param attacks the attacks associated with the unit
     * @param skills the skills associated with the unit
     * @param ability the optional ability definition
     * @param movementRules the base movement rules
     * @throws IllegalArgumentException if a required value or collection is null
     */
    public UnitDefinition(
            String id,
            String identifier,
            String displayName,
            int maxHealth,
            boolean isPlayerUnit,
            List<AttackDefinition> attacks,
            List<SkillDefinition> skills,
            AbilityDefinition ability,
            MovementRules movementRules) {
        if (id == null || identifier == null || displayName == null
                || attacks == null || skills == null || movementRules == null
                || attacks.stream().anyMatch(value -> value == null)
                || skills.stream().anyMatch(value -> value == null)) {
            throw new IllegalArgumentException("Unit definition is missing required data.");
        }
        this.id = id;
        this.identifier = identifier;
        this.displayName = displayName;
        this.maxHealth = maxHealth;
        this.isPlayerUnit = isPlayerUnit;
        this.attacks = List.copyOf(attacks);
        this.skills = List.copyOf(skills);
        this.ability = ability;
        this.movementRules = movementRules;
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
     * Returns this unit's maximum health.
     *
     * @return the maximum health
     */
    public int getMaxHealth() {
        return maxHealth;
    }

    /**
     * Indicates whether this definition is the game's Player Unit definition.
     *
     * @return {@code true} if this definition represents a Player Unit
     */
    public boolean isPlayerUnit() {
        return isPlayerUnit;
    }

    /**
     * Returns the attacks associated with this unit.
     *
     * @return an immutable attack list in definition order
     */
    public List<AttackDefinition> getAttacks() {
        return attacks;
    }

    /**
     * Returns the skills associated with this unit.
     *
     * @return an immutable skill list in definition order
     */
    public List<SkillDefinition> getSkills() {
        return skills;
    }

    /**
     * Returns the optional ability associated with this unit.
     *
     * @return the ability definition, or {@code null} if none is configured
     */
    public AbilityDefinition getAbility() {
        return ability;
    }

    /**
     * Returns this unit's base movement rules.
     *
     * @return the movement rules
     */
    public MovementRules getMovementRules() {
        return movementRules;
    }
}

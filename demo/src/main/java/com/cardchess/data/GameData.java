package com.cardchess.data;

import com.cardchess.model.GameDefinition;
import com.cardchess.model.abilities.AbilityDefinition;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.effects.AttackDefinition;
import com.cardchess.model.effects.SkillDefinition;
import com.cardchess.model.status.StatusEffectDefinition;
import com.cardchess.model.units.UnitDefinition;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;

/**
 * Complete immutable set of definition registries for one loaded dataset.
 */
public final class GameData {
    private final GameDefinitionRegistry<CardDefinition> cards;
    private final GameDefinitionRegistry<UnitDefinition> units;
    private final GameDefinitionRegistry<AbilityDefinition> abilities;
    private final GameDefinitionRegistry<AttackDefinition> attacks;
    private final GameDefinitionRegistry<SkillDefinition> skills;
    private final GameDefinitionRegistry<StatusEffectDefinition> statusEffects;
    private final Map<Class<? extends GameDefinition>, GameDefinitionRegistry<? extends GameDefinition>> registries;

    /**
     * Creates complete game data from all definition registries.
     *
     * @param cards card registry
     * @param units unit registry
     * @param abilities ability registry
     * @param attacks attack registry
     * @param skills skill registry
     * @param statusEffects status-effect registry
     */
    public GameData(
            GameDefinitionRegistry<CardDefinition> cards,
            GameDefinitionRegistry<UnitDefinition> units,
            GameDefinitionRegistry<AbilityDefinition> abilities,
            GameDefinitionRegistry<AttackDefinition> attacks,
            GameDefinitionRegistry<SkillDefinition> skills,
            GameDefinitionRegistry<StatusEffectDefinition> statusEffects) {
        this.cards = Objects.requireNonNull(cards, "cards");
        this.units = Objects.requireNonNull(units, "units");
        this.abilities = Objects.requireNonNull(abilities, "abilities");
        this.attacks = Objects.requireNonNull(attacks, "attacks");
        this.skills = Objects.requireNonNull(skills, "skills");
        this.statusEffects = Objects.requireNonNull(statusEffects, "statusEffects");
        registries = Map.of(
                CardDefinition.class, cards,
                UnitDefinition.class, units,
                AbilityDefinition.class, abilities,
                AttackDefinition.class, attacks,
                SkillDefinition.class, skills,
                StatusEffectDefinition.class, statusEffects);
    }

    /**
     * Returns a registered definition by ID.
     *
     * @param type registered definition type
     * @param id definition ID
     * @param <T> definition type
     * @return matching definition
     * @throws IllegalArgumentException if the type is not registered or the ID is unknown
     */
    public <T extends GameDefinition> T getDefinitionById(Class<T> type, String id) {
        return type.cast(registry(type).getById(id));
    }

    /**
     * Returns a registered definition by identifier.
     *
     * @param type registered definition type
     * @param identifier definition identifier
     * @param <T> definition type
     * @return matching definition
     * @throws IllegalArgumentException if the type is not registered or the identifier is unknown
     */
    public <T extends GameDefinition> T getDefinitionByIdentifier(Class<T> type, String identifier) {
        return type.cast(registry(type).getByIdentifier(identifier));
    }

    /**
     * Returns all registered card definitions.
     *
     * @return an unmodifiable collection of card definitions
     */
    public Collection<CardDefinition> getCardDefinitions() {
        return cards.getAll();
    }

    /**
     * Returns all registered unit definitions.
     *
     * @return an unmodifiable collection of unit definitions
     */
    public Collection<UnitDefinition> getUnitDefinitions() {
        return units.getAll();
    }

    private GameDefinitionRegistry<? extends GameDefinition> registry(Class<?> type) {
        Objects.requireNonNull(type, "type");
        GameDefinitionRegistry<? extends GameDefinition> registry = registries.get(type);
        if (registry == null) {
            throw new IllegalArgumentException("No definition registry is configured for " + type.getName() + ".");
        }
        return registry;
    }
}

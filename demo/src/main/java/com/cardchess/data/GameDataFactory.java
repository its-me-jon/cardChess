package com.cardchess.data;

import com.cardchess.model.abilities.AbilityDefinition;
import com.cardchess.model.cards.AttackCardDefinition;
import com.cardchess.model.cards.CardDefinition;
import com.cardchess.model.cards.SkillCardDefinition;
import com.cardchess.model.cards.UnitCardDefinition;
import com.cardchess.model.effects.AttackDefinition;
import com.cardchess.model.effects.DataBackedAttackDefinition;
import com.cardchess.model.effects.DataBackedSkillDefinition;
import com.cardchess.model.effects.EffectDefinition;
import com.cardchess.model.effects.EffectType;
import com.cardchess.model.effects.SkillDefinition;
import com.cardchess.model.movement.MovementPattern;
import com.cardchess.model.movement.MovementRules;
import com.cardchess.model.status.StatusEffectDefinition;
import com.cardchess.model.targeting.TargetSelectionMethod;
import com.cardchess.model.targeting.TargetSelectionPattern;
import com.cardchess.model.targeting.TargetSelectionRule;
import com.cardchess.model.targeting.TargetSpecification;
import com.cardchess.model.units.UnitDefinition;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Constructs model definitions from validated JSON nodes and resolved registries.
 */
public final class GameDataFactory {
    /**
     * Creates an attack definition from JSON data.
     *
     * @param data attack definition node
     * @param statusEffects status-effect registry used to resolve effect references
     * @return constructed attack definition
     */
    public AttackDefinition createAttack(
            JsonNode data, GameDefinitionRegistry<StatusEffectDefinition> statusEffects) {
        requireObject(data, "attack");
        return new DataBackedAttackDefinition(
                text(data, "id"),
                text(data, "identifier"),
                text(data, "displayName"),
                createEffects(data.get("effects"), statusEffects),
                integer(data, "maxRange"),
                bool(data, "requiresLineOfSight"));
    }

    /**
     * Creates a skill definition from JSON data.
     *
     * @param data skill definition node
     * @param statusEffects status-effect registry used to resolve effect references
     * @return constructed skill definition
     */
    public SkillDefinition createSkill(
            JsonNode data, GameDefinitionRegistry<StatusEffectDefinition> statusEffects) {
        requireObject(data, "skill");
        return new DataBackedSkillDefinition(
                text(data, "id"),
                text(data, "identifier"),
                text(data, "displayName"),
                createEffects(data.get("effects"), statusEffects),
                integer(data, "maxRange"),
                bool(data, "requiresLineOfSight"));
    }

    /**
     * Creates a unit definition after resolving its attack, skill, and optional ability references.
     *
     * @param data unit definition node
     * @param attacks attack registry
     * @param skills skill registry
     * @param abilities ability registry
     * @return constructed unit definition
     */
    public UnitDefinition createUnit(
            JsonNode data,
            GameDefinitionRegistry<AttackDefinition> attacks,
            GameDefinitionRegistry<SkillDefinition> skills,
            GameDefinitionRegistry<AbilityDefinition> abilities) {
        requireObject(data, "unit");
        List<AttackDefinition> resolvedAttacks = new ArrayList<>();
        for (JsonNode reference : array(data, "attacks")) {
            resolvedAttacks.add(attacks.getByIdentifier(reference.textValue()));
        }
        List<SkillDefinition> resolvedSkills = new ArrayList<>();
        for (JsonNode reference : array(data, "skills")) {
            resolvedSkills.add(skills.getByIdentifier(reference.textValue()));
        }

        JsonNode abilityIdentifier = data.get("abilityIdentifier");
        AbilityDefinition ability = null;
        if (abilityIdentifier != null && !abilityIdentifier.isNull()) {
            ability = abilities.getByIdentifier(abilityIdentifier.textValue());
        }

        JsonNode movement = data.get("movementRules");
        requireObject(movement, "unit movementRules");
        MovementRules movementRules = new MovementRules(
                enumValue(MovementPattern.class, movement, "movementPattern"),
                integer(movement, "maxDistance"),
                bool(movement, "canJumpOverOccupiedSpaces"));

        return new UnitDefinition(
                text(data, "id"),
                text(data, "identifier"),
                text(data, "displayName"),
                integer(data, "maxHealth"),
                bool(data, "isPlayerUnit"),
                resolvedAttacks,
                resolvedSkills,
                ability,
                movementRules);
    }

    /**
     * Creates the appropriate card-definition subclass after resolving its definition reference.
     *
     * @param data card definition node
     * @param units unit registry
     * @param attacks attack registry
     * @param skills skill registry
     * @return constructed card definition
     */
    public CardDefinition createCard(
            JsonNode data,
            GameDefinitionRegistry<UnitDefinition> units,
            GameDefinitionRegistry<AttackDefinition> attacks,
            GameDefinitionRegistry<SkillDefinition> skills) {
        requireObject(data, "card");
        String id = text(data, "id");
        String identifier = text(data, "identifier");
        String displayName = text(data, "displayName");
        String definitionIdentifier = text(data, "definitionIdentifier");
        return switch (text(data, "cardType")) {
            case "UNIT" -> new UnitCardDefinition(
                    id, identifier, displayName, units.getByIdentifier(definitionIdentifier));
            case "ATTACK" -> new AttackCardDefinition(
                    id, identifier, displayName, attacks.getByIdentifier(definitionIdentifier));
            case "SKILL" -> new SkillCardDefinition(
                    id, identifier, displayName, skills.getByIdentifier(definitionIdentifier));
            default -> throw new IllegalArgumentException("Unsupported cardType '" + text(data, "cardType") + "'.");
        };
    }

    private static List<EffectDefinition> createEffects(
            JsonNode effects, GameDefinitionRegistry<StatusEffectDefinition> statusEffects) {
        if (effects == null || !effects.isArray()) {
            throw new IllegalArgumentException("Effect source 'effects' must be an array.");
        }
        List<EffectDefinition> result = new ArrayList<>();
        for (JsonNode effect : effects) {
            JsonNode selection = effect.get("targetSelectionRule");
            List<String> unitTypeIdentifiers = new ArrayList<>();
            for (JsonNode identifier : array(selection, "unitTypeIdentifiers")) {
                unitTypeIdentifiers.add(identifier.textValue());
            }
            TargetSelectionRule targetSelectionRule = new TargetSelectionRule(
                    enumValue(TargetSpecification.class, selection, "targetSpecification"),
                    enumValue(TargetSelectionMethod.class, selection, "selectionMethod"),
                    enumValue(TargetSelectionPattern.class, selection, "selectionPattern"),
                    unitTypeIdentifiers);

            JsonNode statusEffectIdentifier = effect.get("statusEffectIdentifier");
            StatusEffectDefinition statusEffect = statusEffectIdentifier == null || statusEffectIdentifier.isNull()
                    ? null
                    : statusEffects.getByIdentifier(statusEffectIdentifier.textValue());
            result.add(new EffectDefinition(
                    enumValue(EffectType.class, effect, "type"),
                    statusEffect,
                    targetSelectionRule,
                    integer(effect, "amount")));
        }
        return List.copyOf(result);
    }

    private static JsonNode array(JsonNode object, String field) {
        JsonNode value = object == null ? null : object.get(field);
        if (value == null || !value.isArray()) {
            throw new IllegalArgumentException("'" + field + "' must be an array.");
        }
        return value;
    }

    private static String text(JsonNode object, String field) {
        JsonNode value = object == null ? null : object.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank()) {
            throw new IllegalArgumentException("'" + field + "' must be a nonblank string.");
        }
        return value.textValue();
    }

    private static int integer(JsonNode object, String field) {
        JsonNode value = object == null ? null : object.get(field);
        if (value == null || !value.isIntegralNumber() || !value.canConvertToInt()) {
            throw new IllegalArgumentException("'" + field + "' must be an integer.");
        }
        return value.intValue();
    }

    private static boolean bool(JsonNode object, String field) {
        JsonNode value = object == null ? null : object.get(field);
        if (value == null || !value.isBoolean()) {
            throw new IllegalArgumentException("'" + field + "' must be a Boolean.");
        }
        return value.booleanValue();
    }

    private static <E extends Enum<E>> E enumValue(Class<E> type, JsonNode object, String field) {
        String value = text(object, field);
        try {
            return Enum.valueOf(type, value);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("'" + field + "' has unsupported value '" + value + "'.", exception);
        }
    }

    private static void requireObject(JsonNode value, String description) {
        Objects.requireNonNull(value, description);
        if (!value.isObject()) {
            throw new IllegalArgumentException(description + " must be a JSON object.");
        }
    }
}

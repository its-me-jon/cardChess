package com.cardchess.data;

import com.cardchess.model.abilities.ActivationType;
import com.cardchess.model.effects.EffectType;
import com.cardchess.model.movement.MovementPattern;
import com.cardchess.model.status.DurationRefreshRule;
import com.cardchess.model.status.DurationType;
import com.cardchess.model.status.StackingPolicy;
import com.cardchess.model.targeting.TargetSelectionMethod;
import com.cardchess.model.targeting.TargetSelectionPattern;
import com.cardchess.model.targeting.TargetSpecification;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class GameDataJsonValidator {
    private static final String[] REGISTRY_FILES = {
        "cards.json", "units.json", "attacks.json", "skills.json", "abilities.json", "status-effects.json"
    };
    private static final Set<String> CARD_TYPES = Set.of("UNIT", "ATTACK", "SKILL");
    private static final Set<String> WORKBOOK_FILES = Set.of(
            "Definitions.xlsx",
            "Effects.xlsx",
            "AbilityTriggers.xlsx",
            "References.xlsx",
            "Relationships.xlsx",
            "StatusEffects.xlsx");
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    GameDataValidationResult validate(Path jsonDirectory) {
        List<String> errors = new ArrayList<>();
        Map<String, ArrayNode> registries = new HashMap<>();
        for (String fileName : REGISTRY_FILES) {
            JsonNode root = readJson(jsonDirectory.resolve(fileName), errors);
            if (root == null) {
                continue;
            }
            if (!root.isArray()) {
                errors.add(fileName + ": expected a top-level JSON array.");
            } else {
                registries.put(fileName, (ArrayNode) root);
            }
        }

        JsonNode manifest = readJson(jsonDirectory.resolve("manifest.json"), errors);
        validateManifest(manifest, errors);
        if (Arrays.stream(REGISTRY_FILES).allMatch(registries::containsKey)) {
            validateRegistries(registries, errors);
        }
        return new GameDataValidationResult(errors);
    }

    private static JsonNode readJson(Path file, List<String> errors) {
        if (!Files.isRegularFile(file)) {
            errors.add(file.getFileName() + ": required JSON file is missing or is not a regular file.");
            return null;
        }
        try {
            JsonNode root = OBJECT_MAPPER.readTree(file.toFile());
            if (root == null || root.isMissingNode()) {
                errors.add(file.getFileName() + ": JSON document is empty.");
                return null;
            }
            return root;
        } catch (JsonProcessingException exception) {
            errors.add(file.getFileName() + ": invalid JSON at line "
                    + exception.getLocation().getLineNr() + ", column "
                    + exception.getLocation().getColumnNr() + ": " + exception.getOriginalMessage());
        } catch (IOException exception) {
            errors.add(file.getFileName() + ": unable to read JSON: " + exception.getMessage());
        }
        return null;
    }

    private static void validateManifest(JsonNode manifest, List<String> errors) {
        String file = "manifest.json";
        if (manifest == null) {
            return;
        }
        if (!manifest.isObject()) {
            errors.add(file + ": expected a JSON object.");
            return;
        }

        String datasetId = requiredText(manifest, "datasetId", file, errors);
        String schemaVersion = requiredText(manifest, "schemaVersion", file, errors);
        String converterVersion = requiredText(manifest, "converterVersion", file, errors);
        String declaredHash = requiredText(manifest, "datasetHash", file, errors);
        JsonNode workbookNode = manifest.get("workbooks");
        Map<String, String> workbookHashes = new HashMap<>();
        if (workbookNode == null || !workbookNode.isObject()) {
            errors.add(file + ": 'workbooks' must be an object.");
        } else {
            workbookNode.fields().forEachRemaining(entry -> {
                JsonNode value = entry.getValue();
                if (!WORKBOOK_FILES.contains(entry.getKey())) {
                    errors.add(file + ": unknown workbook entry '" + entry.getKey() + "'.");
                } else if (!value.isTextual() || !value.textValue().matches("[0-9a-f]{64}")) {
                    errors.add(file + ": workbook hash for '" + entry.getKey()
                            + "' must be a lowercase SHA-256 digest.");
                } else {
                    workbookHashes.put(entry.getKey(), value.textValue());
                }
            });
            if (!workbookHashes.keySet().equals(WORKBOOK_FILES)) {
                errors.add(file + ": 'workbooks' must contain hashes for all six source workbooks.");
            }
        }

        if (schemaVersion != null && !GameDataVersionInfo.SCHEMA_VERSION.equals(schemaVersion)) {
            errors.add(file + ": unsupported schemaVersion '" + schemaVersion + "'.");
        }
        if (converterVersion != null && !GameDataVersionInfo.CONVERTER_VERSION.equals(converterVersion)) {
            errors.add(file + ": unsupported converterVersion '" + converterVersion + "'.");
        }
        if (datasetId != null && datasetId.isBlank()) {
            errors.add(file + ": 'datasetId' must not be blank.");
        }
        if (declaredHash != null && !declaredHash.matches("[0-9a-f]{64}")) {
            errors.add(file + ": 'datasetHash' must be a lowercase SHA-256 digest.");
        }
        if (schemaVersion != null && converterVersion != null && declaredHash != null
                && workbookHashes.keySet().equals(WORKBOOK_FILES)) {
            String actualHash = GameDataVersionInfo.calculateDatasetHash(
                    schemaVersion, converterVersion, workbookHashes);
            if (!declaredHash.equals(actualHash)) {
                errors.add(file + ": datasetHash does not match schemaVersion, converterVersion, and workbook hashes.");
            }
        }
    }

    private static void validateRegistries(Map<String, ArrayNode> registries, List<String> errors) {
        Map<String, Set<String>> identifiers = new HashMap<>();
        identifiers.put("units.json", validateDefinitions("units.json", registries.get("units.json"), errors));
        identifiers.put(
                "attacks.json", validateDefinitions("attacks.json", registries.get("attacks.json"), errors));
        identifiers.put(
                "skills.json", validateDefinitions("skills.json", registries.get("skills.json"), errors));
        identifiers.put(
                "abilities.json", validateDefinitions("abilities.json", registries.get("abilities.json"), errors));
        identifiers.put(
                "status-effects.json",
                validateDefinitions("status-effects.json", registries.get("status-effects.json"), errors));
        identifiers.put("cards.json", validateDefinitions("cards.json", registries.get("cards.json"), errors));

        validateCards(registries.get("cards.json"), identifiers, errors);
        validateUnits(registries.get("units.json"), identifiers, errors);
        validateEffects("attacks.json", registries.get("attacks.json"), identifiers, errors);
        validateEffects("skills.json", registries.get("skills.json"), identifiers, errors);
        validateAbilities(registries.get("abilities.json"), identifiers, errors);
        validateStatusEffects(registries.get("status-effects.json"), errors);
    }

    private static Set<String> validateDefinitions(
            String file, ArrayNode definitions, List<String> errors) {
        Set<String> identifiers = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (int index = 0; index < definitions.size(); index++) {
            JsonNode definition = definitions.get(index);
            String path = rowPath(file, index);
            if (!definition.isObject()) {
                errors.add(path + ": expected a JSON object.");
                continue;
            }
            String id = requiredText(definition, "id", path, errors);
            String identifier = requiredText(definition, "identifier", path, errors);
            requiredText(definition, "displayName", path, errors);
            addUnique(id, ids, path, "id", errors);
            addUnique(identifier, identifiers, path, "identifier", errors);
        }
        return identifiers;
    }

    private static void validateCards(
            ArrayNode cards, Map<String, Set<String>> identifiers, List<String> errors) {
        for (int index = 0; index < cards.size(); index++) {
            JsonNode card = cards.get(index);
            String path = rowPath("cards.json", index);
            if (!card.isObject()) {
                continue;
            }
            String cardType = requiredText(card, "cardType", path, errors);
            String definitionIdentifier = requiredText(card, "definitionIdentifier", path, errors);
            if (cardType == null) {
                continue;
            }
            if (!CARD_TYPES.contains(cardType)) {
                errors.add(path + " / cardType: unsupported value '" + cardType + "'.");
                continue;
            }
            String targetFile = switch (cardType) {
                case "UNIT" -> "units.json";
                case "ATTACK" -> "attacks.json";
                case "SKILL" -> "skills.json";
                default -> throw new IllegalStateException("Card type was not checked.");
            };
            if (definitionIdentifier != null
                    && !identifiers.getOrDefault(targetFile, Set.of()).contains(definitionIdentifier)) {
                errors.add(path + " / definitionIdentifier: '" + definitionIdentifier
                        + "' does not resolve in " + targetFile + ".");
            }
        }
    }

    private static void validateUnits(
            ArrayNode units, Map<String, Set<String>> identifiers, List<String> errors) {
        int playerUnitCount = 0;
        for (int index = 0; index < units.size(); index++) {
            JsonNode unit = units.get(index);
            String path = rowPath("units.json", index);
            if (!unit.isObject()) {
                continue;
            }
            requiredInteger(unit, "maxHealth", path, errors);
            JsonNode playerFlag = requiredBoolean(unit, "isPlayerUnit", path, errors);
            if (playerFlag != null && playerFlag.booleanValue()) {
                playerUnitCount++;
            }
            JsonNode movement = unit.get("movementRules");
            if (movement == null || !movement.isObject()) {
                errors.add(path + " / movementRules: expected a JSON object.");
            } else {
                enumValue(movement, "movementPattern", MovementPattern.class, path + " / movementRules", errors);
                requiredInteger(movement, "maxDistance", path + " / movementRules", errors);
                requiredBoolean(
                        movement, "canJumpOverOccupiedSpaces", path + " / movementRules", errors);
            }
            validateReferenceArray(unit, "attacks", "attacks.json", identifiers, path, errors);
            validateReferenceArray(unit, "skills", "skills.json", identifiers, path, errors);
            String abilityIdentifier =
        requiredNullableText(unit, "abilityIdentifier", path, errors);
            if (abilityIdentifier != null
                    && !identifiers.getOrDefault("abilities.json", Set.of()).contains(abilityIdentifier)) {
                errors.add(path + " / abilityIdentifier: '" + abilityIdentifier
                        + "' does not resolve in abilities.json.");
            }
        }
        if (playerUnitCount != 1) {
            errors.add("units.json: expected exactly one Player Unit; found " + playerUnitCount + ".");
        }
    }

    private static void validateEffects(
            String file, ArrayNode sources, Map<String, Set<String>> identifiers, List<String> errors) {
        for (int sourceIndex = 0; sourceIndex < sources.size(); sourceIndex++) {
            JsonNode source = sources.get(sourceIndex);
            String sourcePath = rowPath(file, sourceIndex);
            if (!source.isObject()) {
                continue;
            }
            requiredInteger(source, "maxRange", sourcePath, errors);
            requiredBoolean(source, "requiresLineOfSight", sourcePath, errors);
            validateEffectArray(source, sourcePath, identifiers, errors);
        }
    }

    private static void validateEffectArray(
            JsonNode source, String sourcePath, Map<String, Set<String>> identifiers, List<String> errors) {
        JsonNode effects = source.get("effects");
        if (effects == null || !effects.isArray()) {
            errors.add(sourcePath + " / effects: expected a JSON array.");
            return;
        }
        for (int effectIndex = 0; effectIndex < effects.size(); effectIndex++) {
            JsonNode effect = effects.get(effectIndex);
            String path = sourcePath + " / effects / " + effectIndex;
            if (!effect.isObject()) {
                errors.add(path + ": expected a JSON object.");
                continue;
            }
            enumValue(effect, "type", EffectType.class, path, errors);
            JsonNode selection = effect.get("targetSelectionRule");
            if (selection == null || !selection.isObject()) {
                errors.add(path + " / targetSelectionRule: expected a JSON object.");
            } else {
                enumValue(selection, "targetSpecification", TargetSpecification.class, path, errors);
                enumValue(selection, "selectionMethod", TargetSelectionMethod.class, path, errors);
                enumValue(selection, "selectionPattern", TargetSelectionPattern.class, path, errors);
                validateReferenceArray(
                        selection, "unitTypeIdentifiers", "units.json", identifiers, path, errors);
            }
            requiredInteger(effect, "amount", path, errors);
            String statusEffectIdentifier =
        requiredNullableText(effect, "statusEffectIdentifier", path, errors);
            if (statusEffectIdentifier != null
                    && !identifiers.getOrDefault("status-effects.json", Set.of()).contains(statusEffectIdentifier)) {
                errors.add(path + " / statusEffectIdentifier: '" + statusEffectIdentifier
                        + "' does not resolve in status-effects.json.");
            }
        }
    }

    private static void validateAbilities(
            ArrayNode abilities, Map<String, Set<String>> identifiers, List<String> errors) {
        for (int index = 0; index < abilities.size(); index++) {
            JsonNode ability = abilities.get(index);
            String path = rowPath("abilities.json", index);
            if (!ability.isObject()) {
                continue;
            }
            enumValue(ability, "activationType", ActivationType.class, path, errors);
            validateEmptyArray(ability, "triggers", path, errors);
            validateEffectArray(ability, path, identifiers, errors);
        }
    }

    private static void validateStatusEffects(ArrayNode statusEffects, List<String> errors) {
        for (int index = 0; index < statusEffects.size(); index++) {
            JsonNode statusEffect = statusEffects.get(index);
            String path = rowPath("status-effects.json", index);
            if (!statusEffect.isObject()) {
                continue;
            }
            enumValue(statusEffect, "stackingPolicy", StackingPolicy.class, path, errors);
            enumValue(statusEffect, "durationType", DurationType.class, path, errors);
            optionalInteger(statusEffect, "duration", path, errors);
            enumValue(statusEffect, "durationRefreshRule", DurationRefreshRule.class, path, errors);
            validateEmptyArray(statusEffect, "behaviors", path, errors);
        }
    }

    private static void validateReferenceArray(
            JsonNode object,
            String field,
            String targetFile,
            Map<String, Set<String>> identifiers,
            String path,
            List<String> errors) {
        JsonNode values = object.get(field);
        if (values == null || !values.isArray()) {
            errors.add(path + " / " + field + ": expected a JSON array.");
            return;
        }
        for (int index = 0; index < values.size(); index++) {
            JsonNode value = values.get(index);
            if (!value.isTextual() || value.textValue().isBlank()) {
                errors.add(path + " / " + field + " / " + index + ": expected a nonblank identifier.");
            } else if (!identifiers.getOrDefault(targetFile, Set.of()).contains(value.textValue())) {
                errors.add(path + " / " + field + " / " + index + ": '"
                        + value.textValue() + "' does not resolve in " + targetFile + ".");
            }
        }
    }

    private static void validateEmptyArray(JsonNode object, String field, String path, List<String> errors) {
        JsonNode value = object.get(field);
        if (value == null || !value.isArray()) {
            errors.add(path + " / " + field + ": expected a JSON array.");
        } else if (!value.isEmpty()) {
            errors.add(path + " / " + field + ": non-empty values are not supported by this dataset contract.");
        }
    }

    private static String requiredText(JsonNode object, String field, String path, List<String> errors) {
        JsonNode value = object.get(field);
        if (value == null || !value.isTextual() || value.textValue().isBlank()) {
            errors.add(path + " / " + field + ": expected a nonblank string.");
            return null;
        }
        return value.textValue();
    }

    private static String requiredNullableText(
            JsonNode object, String field, String path, List<String> errors) {
        JsonNode value = object.get(field);
        if (value == null) {
            errors.add(path + " / " + field + ": required field must be a string or null.");
            return null;
        }
        if (value.isNull()) {
            return null;
        }
        if (!value.isTextual()) {
            errors.add(path + " / " + field + ": expected a string or null.");
            return null;
        }
        return value.textValue();
    }

    private static void requiredInteger(JsonNode object, String field, String path, List<String> errors) {
        JsonNode value = object.get(field);
        if (value == null || !value.isIntegralNumber() || !value.canConvertToInt()) {
            errors.add(path + " / " + field + ": expected an integer.");
        }
    }

    private static void optionalInteger(JsonNode object, String field, String path, List<String> errors) {
        JsonNode value = object.get(field);
        if (value == null || value.isNull()) {
            return;
        }
        if (!value.isIntegralNumber() || !value.canConvertToInt()) {
            errors.add(path + " / " + field + ": expected an integer or null.");
        }
    }

    private static JsonNode requiredBoolean(JsonNode object, String field, String path, List<String> errors) {
        JsonNode value = object.get(field);
        if (value == null || !value.isBoolean()) {
            errors.add(path + " / " + field + ": expected a Boolean.");
            return null;
        }
        return value;
    }

    private static <E extends Enum<E>> void enumValue(
            JsonNode object, String field, Class<E> enumType, String path, List<String> errors) {
        String value = requiredText(object, field, path, errors);
        if (value != null) {
            try {
                Enum.valueOf(enumType, value);
            } catch (IllegalArgumentException exception) {
                errors.add(path + " / " + field + ": unsupported value '" + value + "'.");
            }
        }
    }

    private static void addUnique(
            String value, Set<String> values, String path, String field, List<String> errors) {
        if (value != null && !values.add(value)) {
            errors.add(path + " / " + field + ": duplicate value '" + value + "'.");
        }
    }

    private static String rowPath(String file, int index) {
        return file + " / row " + (index + 1);
    }
}

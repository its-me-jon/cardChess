package com.cardchess.data;

import com.cardchess.data.ExcelWorkbookDataReader.CellValue;
import com.cardchess.data.ExcelWorkbookDataReader.WorkbookRow;
import com.cardchess.model.effects.EffectType;
import com.cardchess.model.movement.MovementPattern;
import com.cardchess.model.targeting.TargetSelectionMethod;
import com.cardchess.model.targeting.TargetSelectionPattern;
import com.cardchess.model.targeting.TargetSpecification;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ss.usermodel.CellType;

final class GameDataSemanticValidator {
    private static final String DEFINITIONS_FILE = "Definitions.xlsx";
    private static final String EFFECTS_FILE = "Effects.xlsx";
    private static final String TRIGGERS_FILE = "AbilityTriggers.xlsx";
    private static final String STATUS_EFFECTS_FILE = "StatusEffects.xlsx";
    private static final Set<String> CARD_TYPES = Set.of("UNIT", "ATTACK", "SKILL");
    private static final Set<String> MOVEMENT_PATTERNS = enumValues(MovementPattern.class);
    private static final Set<String> EFFECT_TYPES = enumValues(EffectType.class);
    private static final Set<String> TARGET_SPECIFICATIONS = enumValues(TargetSpecification.class);
    private static final Set<String> SELECTION_METHODS = enumValues(TargetSelectionMethod.class);
    private static final Set<String> SELECTION_PATTERNS = enumValues(TargetSelectionPattern.class);

    private final ExcelWorkbookDataReader workbookDataReader = new ExcelWorkbookDataReader();

    GameDataValidationResult validate(Path workbookDirectory) {
        List<String> errors = new ArrayList<>();
        Map<String, Map<String, List<WorkbookRow>>> workbookRows = readWorkbooks(workbookDirectory, errors);
        if (!errors.isEmpty()) {
            return new GameDataValidationResult(errors);
        }

        Validation validation = new Validation(workbookRows);
        validation.validateDefinitions();
        validation.validateCards();
        validation.validateUnits();
        validation.validateAttacksAndSkills();
        validation.validateEffects();
        validation.validateAdditionalReferences();
        return new GameDataValidationResult(validation.errors);
    }

    private Map<String, Map<String, List<WorkbookRow>>> readWorkbooks(
            Path workbookDirectory, List<String> errors) {
        Map<String, Map<String, List<WorkbookRow>>> result = new HashMap<>();
        for (String fileName : List.of(
                DEFINITIONS_FILE, EFFECTS_FILE, TRIGGERS_FILE, STATUS_EFFECTS_FILE)) {
            try {
                result.put(
                        fileName,
                        workbookDataReader.readRows(workbookDirectory.resolve(fileName)));
            } catch (IOException | InvalidFormatException | EncryptedDocumentException | POIXMLException exception) {
                String detail = exception.getMessage();
                errors.add(fileName + ": unable to read workbook data"
                        + (detail == null || detail.isBlank() ? "." : ": " + detail));
            }
        }
        return result;
    }

    private static <E extends Enum<E>> Set<String> enumValues(Class<E> enumType) {
        Set<String> values = new HashSet<>();
        for (E value : enumType.getEnumConstants()) {
            values.add(value.name());
        }
        return Set.copyOf(values);
    }

    private static final class Validation {
        private final Map<String, Map<String, List<WorkbookRow>>> workbookRows;
        private final Map<String, DefinitionIndex> definitionsBySheet = new HashMap<>();
        private final List<String> errors = new ArrayList<>();

        private Validation(Map<String, Map<String, List<WorkbookRow>>> workbookRows) {
            this.workbookRows = workbookRows;
        }

        private void validateDefinitions() {
            validateDefinitionCollection(DEFINITIONS_FILE, "Cards");
            validateDefinitionCollection(DEFINITIONS_FILE, "Units");
            validateDefinitionCollection(DEFINITIONS_FILE, "Abilities");
            validateDefinitionCollection(DEFINITIONS_FILE, "Attacks");
            validateDefinitionCollection(DEFINITIONS_FILE, "Skills");
            validateDefinitionCollection(STATUS_EFFECTS_FILE, "StatusEffects");
        }

        private void validateDefinitionCollection(String fileName, String sheetName) {
            DefinitionIndex index = new DefinitionIndex();
            definitionsBySheet.put(sheetName, index);
            Map<String, Integer> firstIdRows = new HashMap<>();
            Map<String, Integer> firstIdentifierRows = new HashMap<>();

            for (WorkbookRow row : rows(fileName, sheetName)) {
                Location location = new Location(fileName, sheetName, row.physicalRow());
                String id = readText(row, "ID", location, true);
                String identifier = readText(row, "Identifier", location, true);
                readText(row, "DisplayName", location, true);

                reportDuplicate(id, firstIdRows, "ID", location);
                reportDuplicate(identifier, firstIdentifierRows, "Identifier", location);
                index.add(new DefinitionRow(row.physicalRow(), id, identifier));
            }
        }

        private void validateCards() {
            for (WorkbookRow row : rows(DEFINITIONS_FILE, "Cards")) {
                Location location = new Location(DEFINITIONS_FILE, "Cards", row.physicalRow());
                String cardType = validateEnum(row, "CardType", location, CARD_TYPES, true);
                String definitionIdentifier = readText(row, "DefinitionIdentifier", location, false);
                if (definitionIdentifier == null || cardType == null) {
                    continue;
                }

                String targetSheet = switch (cardType) {
                    case "UNIT" -> "Units";
                    case "ATTACK" -> "Attacks";
                    case "SKILL" -> "Skills";
                    default -> null;
                };
                if (targetSheet != null) {
                    resolveIdentifier(
                            definitionsBySheet.get(targetSheet),
                            definitionIdentifier,
                            location,
                            "DefinitionIdentifier",
                            targetSheet);
                }
            }
        }

        private void validateUnits() {
            int playerUnitCount = 0;
            for (WorkbookRow row : rows(DEFINITIONS_FILE, "Units")) {
                Location location = new Location(DEFINITIONS_FILE, "Units", row.physicalRow());
                validateInteger(row, "MaxHealth", location);
                validateInteger(row, "MaxDistance", location);
                validateBoolean(row, "CanJumpOverOccupiedSpaces", location);
                Boolean isPlayerUnit = validateBoolean(row, "IsPlayerUnit", location);
                if (Boolean.TRUE.equals(isPlayerUnit)) {
                    playerUnitCount++;
                }
                validateEnum(row, "MovementPattern", location, MOVEMENT_PATTERNS, false);

                validateIdentifierListReference(row, "Attacks", location, "Attacks");
                validateIdentifierListReference(row, "Skills", location, "Skills");
                validateIdentifierReference(row, "Ability", location, "Abilities");
            }
            if (playerUnitCount != 1) {
                errors.add(DEFINITIONS_FILE + " / Units / IsPlayerUnit: expected exactly one Player Unit, found "
                        + playerUnitCount + ".");
            }
        }

        private void validateAttacksAndSkills() {
            validateRangeDefinitions("Attacks");
            validateRangeDefinitions("Skills");
        }

        private void validateRangeDefinitions(String sheetName) {
            for (WorkbookRow row : rows(DEFINITIONS_FILE, sheetName)) {
                Location location = new Location(DEFINITIONS_FILE, sheetName, row.physicalRow());
                validateInteger(row, "MaxRange", location);
                validateBoolean(row, "RequiresLineOfSight", location);
            }
        }

        private void validateEffects() {
            validateEffectSheet("AbilityEffects", "Abilities", "AbilityName");
            validateEffectSheet("AttackEffects", "Attacks", "AttackName");
            validateEffectSheet("SkillEffects", "Skills", "SkillName");
        }

        private void validateEffectSheet(String sheetName, String sourceSheet, String sourceIdentifierField) {
            for (WorkbookRow row : rows(EFFECTS_FILE, sheetName)) {
                Location location = new Location(EFFECTS_FILE, sheetName, row.physicalRow());
                validateEnum(row, "EffectType", location, EFFECT_TYPES, false);
                validateEnum(row, "TargetSpecification", location, TARGET_SPECIFICATIONS, false);
                validateEnum(row, "SelectionMethod", location, SELECTION_METHODS, false);
                validateEnum(row, "SelectionPattern", location, SELECTION_PATTERNS, false);
                validateInteger(row, "Amount", location);
                validateEffectSource(row, location, sourceSheet, sourceIdentifierField);
                validateIdentifierListReference(
                        row, "UnitTypeIdentifiers", location, "Units");
                validateIdentifierReference(
                        row, "StatusEffectIdentifier", location, "StatusEffects");
            }
        }

        private void validateEffectSource(
                WorkbookRow row, Location location, String sourceSheet, String sourceIdentifierField) {
            String sourceId = readText(row, "SourceID", location, false);
            String sourceIdentifier = readText(row, sourceIdentifierField, location, false);
            DefinitionIndex sourceIndex = definitionsBySheet.get(sourceSheet);
            DefinitionRow byId = sourceId == null
                    ? null
                    : resolveId(sourceIndex, sourceId, location, "SourceID", sourceSheet);
            DefinitionRow byIdentifier = sourceIdentifier == null
                    ? null
                    : resolveIdentifier(
                            sourceIndex, sourceIdentifier, location, sourceIdentifierField, sourceSheet);
            if (byId != null && byIdentifier != null && !byId.equals(byIdentifier)) {
                addError(
                        location,
                        sourceIdentifierField,
                        "does not identify the same source as SourceID '" + sourceId + "'.");
            }
        }

        private void validateAdditionalReferences() {
            Set<String> triggerIds = new HashSet<>();
            for (WorkbookRow row : rows(TRIGGERS_FILE, "AbilityTriggers")) {
                Location location = new Location(TRIGGERS_FILE, "AbilityTriggers", row.physicalRow());
                String triggerId = readText(row, "AbilityTriggerID", location, false);
                if (triggerId != null) {
                    triggerIds.add(triggerId);
                }
                String abilityId = readText(row, "AbilityID", location, false);
                if (abilityId != null) {
                    resolveId(
                            definitionsBySheet.get("Abilities"),
                            abilityId,
                            location,
                            "AbilityID",
                            "Abilities");
                }
            }

            for (WorkbookRow row : rows(TRIGGERS_FILE, "AbilityTriggerConditions")) {
                Location location = new Location(TRIGGERS_FILE, "AbilityTriggerConditions", row.physicalRow());
                String triggerId = readText(row, "AbilityTriggerID", location, false);
                if (triggerId != null && !triggerIds.contains(triggerId)) {
                    addError(location, "AbilityTriggerID", "references an unknown AbilityTriggerID '" + triggerId + "'.");
                }
            }

            for (WorkbookRow row : rows(STATUS_EFFECTS_FILE, "StatusEffectBehaviors")) {
                Location location = new Location(STATUS_EFFECTS_FILE, "StatusEffectBehaviors", row.physicalRow());
                validateIdentifierReference(row, "StatusEffectIdentifier", location, "StatusEffects");
            }
        }

        private void validateIdentifierListReference(
                WorkbookRow row, String field, Location location, String targetSheet) {
            String value = readText(row, field, location, false);
            if (value == null) {
                return;
            }
            String[] identifiers = value.split(",", -1);
            for (String item : identifiers) {
                String identifier = item.trim();
                if (identifier.isEmpty()) {
                    addError(location, field, "contains an empty identifier.");
                } else {
                    resolveIdentifier(
                            definitionsBySheet.get(targetSheet),
                            identifier,
                            location,
                            field,
                            targetSheet);
                }
            }
        }

        private void validateIdentifierReference(
                WorkbookRow row, String field, Location location, String targetSheet) {
            String identifier = readText(row, field, location, false);
            if (identifier != null) {
                resolveIdentifier(
                        definitionsBySheet.get(targetSheet),
                        identifier,
                        location,
                        field,
                        targetSheet);
            }
        }

        private DefinitionRow resolveId(
                DefinitionIndex index,
                String value,
                Location location,
                String field,
                String targetSheet) {
            return resolve(index == null ? List.of() : index.byId(value), location, field, targetSheet, value);
        }

        private DefinitionRow resolveIdentifier(
                DefinitionIndex index,
                String value,
                Location location,
                String field,
                String targetSheet) {
            return resolve(
                    index == null ? List.of() : index.byIdentifier(value),
                    location,
                    field,
                    targetSheet,
                    value);
        }

        private DefinitionRow resolve(
                List<DefinitionRow> matches,
                Location location,
                String field,
                String targetSheet,
                String value) {
            if (matches.isEmpty()) {
                addError(location, field, "references unknown " + targetSheet + " definition '" + value + "'.");
                return null;
            }
            if (matches.size() > 1) {
                addError(location, field, "references ambiguous " + targetSheet + " definition '" + value + "'.");
                return null;
            }
            return matches.get(0);
        }

        private String validateEnum(
                WorkbookRow row,
                String field,
                Location location,
                Set<String> allowedValues,
                boolean required) {
            String value = readText(row, field, location, required);
            if (value == null) {
                return null;
            }
            if (!allowedValues.contains(value)) {
                addError(location, field, "has unsupported value '" + value + "'.");
                return null;
            }
            return value;
        }

        private String readText(WorkbookRow row, String field, Location location, boolean required) {
            CellValue value = row.cells().get(field);
            if (value == null) {
                if (required) {
                    addError(location, field, "must contain nonblank text.");
                }
                return null;
            }
            if (value.type() != CellType.STRING) {
                addError(location, field, "must be a text cell.");
                return null;
            }
            if (value.text().isBlank()) {
                if (required) {
                    addError(location, field, "must contain nonblank text.");
                }
                return null;
            }
            return value.text();
        }

        private void validateInteger(WorkbookRow row, String field, Location location) {
            CellValue value = row.cells().get(field);
            if (value == null || (value.type() == CellType.STRING && value.text().isBlank())) {
                return;
            }
            if (value.type() != CellType.NUMERIC) {
                addError(location, field, "must be a numeric integer cell.");
            } else if (!Double.isFinite(value.number()) || value.number() != Math.rint(value.number())) {
                addError(location, field, "must contain an integer value.");
            }
        }

        private Boolean validateBoolean(WorkbookRow row, String field, Location location) {
            CellValue value = row.cells().get(field);
            if (value == null || (value.type() == CellType.STRING && value.text().isBlank())) {
                return null;
            }
            if (value.type() != CellType.BOOLEAN) {
                addError(location, field, "must be a Boolean cell.");
                return null;
            }
            return value.booleanValue();
        }

        private void reportDuplicate(
                String value, Map<String, Integer> firstRows, String field, Location location) {
            if (value == null) {
                return;
            }
            Integer firstRow = firstRows.putIfAbsent(value, location.rowNumber());
            if (firstRow != null) {
                addError(location, field, "duplicates the value first defined on row " + firstRow + ".");
            }
        }

        private void addError(Location location, String field, String detail) {
            errors.add(location.prefix() + " / " + field + ": " + detail);
        }

        private List<WorkbookRow> rows(String fileName, String sheetName) {
            Map<String, List<WorkbookRow>> sheets = workbookRows.get(fileName);
            return sheets == null ? List.of() : sheets.getOrDefault(sheetName, List.of());
        }
    }

    private record Location(String fileName, String sheetName, int rowNumber) {
        private String prefix() {
            return fileName + " / " + sheetName + " / row " + rowNumber;
        }
    }

    private record DefinitionRow(int physicalRow, String id, String identifier) {
    }

    private static final class DefinitionIndex {
        private final Map<String, List<DefinitionRow>> definitionsById = new HashMap<>();
        private final Map<String, List<DefinitionRow>> definitionsByIdentifier = new HashMap<>();

        private void add(DefinitionRow definition) {
            if (definition.id() != null) {
                definitionsById.computeIfAbsent(definition.id(), ignored -> new ArrayList<>()).add(definition);
            }
            if (definition.identifier() != null) {
                definitionsByIdentifier
                        .computeIfAbsent(definition.identifier(), ignored -> new ArrayList<>())
                        .add(definition);
            }
        }

        private List<DefinitionRow> byId(String id) {
            return definitionsById.getOrDefault(id, List.of());
        }

        private List<DefinitionRow> byIdentifier(String identifier) {
            return definitionsByIdentifier.getOrDefault(identifier, List.of());
        }
    }
}

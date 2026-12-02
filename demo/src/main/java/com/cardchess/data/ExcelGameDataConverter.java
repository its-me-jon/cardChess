package com.cardchess.data;

import com.cardchess.data.ExcelWorkbookDataReader.CellValue;
import com.cardchess.data.ExcelWorkbookDataReader.WorkbookRow;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.nio.file.Path;
import org.apache.poi.EncryptedDocumentException;
import org.apache.poi.openxml4j.exceptions.InvalidFormatException;
import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.ss.usermodel.CellType;

/**
 * Converts the approved workbook dataset into JSON registry files.
 */
public final class ExcelGameDataConverter {
    private static final String DEFINITIONS_FILE = "Definitions.xlsx";
    private static final String EFFECTS_FILE = "Effects.xlsx";
    private static final String TRIGGERS_FILE = "AbilityTriggers.xlsx";
    private static final String REFERENCES_FILE = "References.xlsx";
    private static final String RELATIONSHIPS_FILE = "Relationships.xlsx";
    private static final String STATUS_EFFECTS_FILE = "StatusEffects.xlsx";
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final ExcelWorkbookDataReader workbookDataReader = new ExcelWorkbookDataReader();

    /**
     * Creates a workbook converter.
     */
    public ExcelGameDataConverter() {
    }

    /**
     * Converts workbook data into a staging directory.
     *
     * @param workbookDirectory directory containing the source workbooks
     * @param outputDirectory directory for generated JSON files
     * @return conversion status and any errors
     */
    public GameDataConversionResult convert(Path workbookDirectory, Path outputDirectory) {
        if (workbookDirectory == null || outputDirectory == null) {
            throw new IllegalArgumentException("Workbook and output directories must not be null.");
        }

        List<String> errors = new ArrayList<>();
        Map<String, Map<String, List<WorkbookRow>>> data = readWorkbooks(workbookDirectory, errors);
        if (!errors.isEmpty()) {
            return failure(errors);
        }

        ArrayNode cards = convertCards(rows(data, DEFINITIONS_FILE, "Cards"), errors);
        ArrayNode units = convertUnits(rows(data, DEFINITIONS_FILE, "Units"), errors);
        ArrayNode abilities = convertAbilities(
                rows(data, DEFINITIONS_FILE, "Abilities"),
                rows(data, EFFECTS_FILE, "AbilityEffects"),
                errors);
        ArrayNode attacks = convertEffectSources(
                rows(data, DEFINITIONS_FILE, "Attacks"),
                rows(data, EFFECTS_FILE, "AttackEffects"),
                "AttackName",
                "attacks.json",
                errors);
        ArrayNode skills = convertEffectSources(
                rows(data, DEFINITIONS_FILE, "Skills"),
                rows(data, EFFECTS_FILE, "SkillEffects"),
                "SkillName",
                "skills.json",
                errors);
        ArrayNode statusEffects = convertStatusEffects(
                rows(data, STATUS_EFFECTS_FILE, "StatusEffects"), errors);

        rejectUnsupportedRows(data, errors);
        if (!errors.isEmpty()) {
            return failure(errors);
        }

        Map<String, ArrayNode> registries = new LinkedHashMap<>();
        registries.put("cards.json", cards);
        registries.put("units.json", units);
        registries.put("attacks.json", attacks);
        registries.put("skills.json", skills);
        registries.put("abilities.json", abilities);
        registries.put("status-effects.json", statusEffects);

        try {
            java.nio.file.Files.createDirectories(outputDirectory);
            for (Map.Entry<String, ArrayNode> registry : registries.entrySet()) {
                OBJECT_MAPPER.writeValue(outputDirectory.resolve(registry.getKey()).toFile(), registry.getValue());
            }
        } catch (IOException exception) {
            errors.add(outputDirectory + ": unable to write converted JSON: " + exception.getMessage());
            return failure(errors);
        }
        return new GameDataConversionResult(true, List.of());
    }

    private Map<String, Map<String, List<WorkbookRow>>> readWorkbooks(
            Path workbookDirectory, List<String> errors) {
        Map<String, Map<String, List<WorkbookRow>>> result = new LinkedHashMap<>();
        for (GameDataSchema.WorkbookSchema workbookSchema : GameDataSchema.WORKBOOKS) {
            try {
                Map<String, List<WorkbookRow>> rows =
                        workbookDataReader.readRows(workbookDirectory.resolve(workbookSchema.fileName()));
                result.put(workbookSchema.fileName(), rows);
                for (GameDataSchema.SheetSchema sheetSchema : workbookSchema.sheets()) {
                    if (!rows.containsKey(sheetSchema.name())) {
                        errors.add(workbookSchema.fileName() + ": required sheet '"
                                + sheetSchema.name() + "' is missing.");
                    }
                }
            } catch (IOException | InvalidFormatException | EncryptedDocumentException | POIXMLException exception) {
                errors.add(workbookSchema.fileName() + ": unable to read workbook"
                        + (exception.getMessage() == null ? "." : ": " + exception.getMessage()));
            }
        }
        return result;
    }

    private static List<WorkbookRow> rows(
            Map<String, Map<String, List<WorkbookRow>>> data, String workbook, String sheet) {
        return data.getOrDefault(workbook, Map.of()).getOrDefault(sheet, List.of());
    }

    private static ArrayNode convertCards(List<WorkbookRow> rows, List<String> errors) {
        ArrayNode result = OBJECT_MAPPER.createArrayNode();
        for (WorkbookRow row : rows) {
            ObjectNode card = OBJECT_MAPPER.createObjectNode();
            putRequiredText(card, "id", row, "ID", DEFINITIONS_FILE, "Cards", errors);
            putRequiredText(card, "identifier", row, "Identifier", DEFINITIONS_FILE, "Cards", errors);
            putRequiredText(card, "displayName", row, "DisplayName", DEFINITIONS_FILE, "Cards", errors);
            putRequiredText(card, "cardType", row, "CardType", DEFINITIONS_FILE, "Cards", errors);
            putRequiredText(
                    card, "definitionIdentifier", row, "DefinitionIdentifier", DEFINITIONS_FILE, "Cards", errors);
            result.add(card);
        }
        return result;
    }

    private static ArrayNode convertUnits(List<WorkbookRow> rows, List<String> errors) {
        ArrayNode result = OBJECT_MAPPER.createArrayNode();
        for (WorkbookRow row : rows) {
            ObjectNode unit = OBJECT_MAPPER.createObjectNode();
            putRequiredText(unit, "id", row, "ID", DEFINITIONS_FILE, "Units", errors);
            putRequiredText(unit, "identifier", row, "Identifier", DEFINITIONS_FILE, "Units", errors);
            putRequiredText(unit, "displayName", row, "DisplayName", DEFINITIONS_FILE, "Units", errors);
            putRequiredInteger(unit, "maxHealth", row, "MaxHealth", DEFINITIONS_FILE, "Units", errors);
            unit.set("attacks", stringList(row, "Attacks", DEFINITIONS_FILE, "Units", errors));
            unit.set("skills", stringList(row, "Skills", DEFINITIONS_FILE, "Units", errors));
            String ability = optionalText(row, "Ability", DEFINITIONS_FILE, "Units", errors);
            if (ability == null) {
                unit.putNull("abilityIdentifier");
            } else {
                unit.put("abilityIdentifier", ability);
            }
            putRequiredBoolean(unit, "isPlayerUnit", row, "IsPlayerUnit", DEFINITIONS_FILE, "Units", errors);

            ObjectNode movementRules = unit.putObject("movementRules");
            putRequiredText(
                    movementRules, "movementPattern", row, "MovementPattern", DEFINITIONS_FILE, "Units", errors);
            putRequiredInteger(
                    movementRules, "maxDistance", row, "MaxDistance", DEFINITIONS_FILE, "Units", errors);
            putRequiredBoolean(
                    movementRules,
                    "canJumpOverOccupiedSpaces",
                    row,
                    "CanJumpOverOccupiedSpaces",
                    DEFINITIONS_FILE,
                    "Units",
                    errors);
            result.add(unit);
        }
        return result;
    }

    private static ArrayNode convertAbilities(
            List<WorkbookRow> rows, List<WorkbookRow> effectRows, List<String> errors) {
        Map<String, List<WorkbookRow>> effectsBySource = new LinkedHashMap<>();
        for (WorkbookRow effectRow : effectRows) {
            String sourceIdentifier = readRequiredText(
                    effectRow, "AbilityName", EFFECTS_FILE, "AbilityEffects", errors);
            if (sourceIdentifier != null) {
                effectsBySource.computeIfAbsent(sourceIdentifier, ignored -> new ArrayList<>()).add(effectRow);
            }
        }

        ArrayNode result = OBJECT_MAPPER.createArrayNode();
        Set<String> definitions = new HashSet<>();
        for (WorkbookRow row : rows) {
            ObjectNode ability = OBJECT_MAPPER.createObjectNode();
            putRequiredText(ability, "id", row, "ID", DEFINITIONS_FILE, "Abilities", errors);
            String identifier = readRequiredText(row, "Identifier", DEFINITIONS_FILE, "Abilities", errors);
            if (identifier != null) {
                ability.put("identifier", identifier);
                definitions.add(identifier);
            }
            putRequiredText(ability, "displayName", row, "DisplayName", DEFINITIONS_FILE, "Abilities", errors);
            putRequiredText(
                    ability, "activationType", row, "ActivationType", DEFINITIONS_FILE, "Abilities", errors);
            ArrayNode effects = ability.putArray("effects");
            for (WorkbookRow effectRow : effectsBySource.getOrDefault(identifier, List.of())) {
                effects.add(convertEffect(effectRow, "AbilityEffects", errors));
            }
            ability.putArray("triggers");
            result.add(ability);
        }

        for (Map.Entry<String, List<WorkbookRow>> entry : effectsBySource.entrySet()) {
            if (!definitions.contains(entry.getKey())) {
                for (WorkbookRow row : entry.getValue()) {
                    errors.add(location(EFFECTS_FILE, "AbilityEffects", row.physicalRow(), "AbilityName")
                            + ": no matching definition '" + entry.getKey() + "'.");
                }
            }
        }
        return result;
    }

    private static ArrayNode convertEffectSources(
            List<WorkbookRow> sourceRows,
            List<WorkbookRow> effectRows,
            String sourceNameHeader,
            String outputFile,
            List<String> errors) {
        String definitionSheet = outputFile.equals("attacks.json") ? "Attacks" : "Skills";
        String effectSheet = outputFile.equals("attacks.json") ? "AttackEffects" : "SkillEffects";
        Map<String, List<WorkbookRow>> effectsBySource = new LinkedHashMap<>();
        for (WorkbookRow effectRow : effectRows) {
            String sourceIdentifier = readRequiredText(
                    effectRow, sourceNameHeader, EFFECTS_FILE, effectSheet, errors);
            if (sourceIdentifier != null) {
                effectsBySource.computeIfAbsent(sourceIdentifier, ignored -> new ArrayList<>()).add(effectRow);
            }
        }

        Set<String> definitions = new HashSet<>();
        ArrayNode result = OBJECT_MAPPER.createArrayNode();
        for (WorkbookRow row : sourceRows) {
            ObjectNode source = OBJECT_MAPPER.createObjectNode();
            putRequiredText(source, "id", row, "ID", DEFINITIONS_FILE, definitionSheet, errors);
            String identifier = readRequiredText(row, "Identifier", DEFINITIONS_FILE, definitionSheet, errors);
            if (identifier != null) {
                source.put("identifier", identifier);
                definitions.add(identifier);
            }
            putRequiredText(source, "displayName", row, "DisplayName", DEFINITIONS_FILE, definitionSheet, errors);
            putRequiredInteger(source, "maxRange", row, "MaxRange", DEFINITIONS_FILE, definitionSheet, errors);
            putRequiredBoolean(
                    source, "requiresLineOfSight", row, "RequiresLineOfSight", DEFINITIONS_FILE, definitionSheet, errors);

            ArrayNode effects = source.putArray("effects");
            for (WorkbookRow effectRow : effectsBySource.getOrDefault(identifier, List.of())) {
                effects.add(convertEffect(effectRow, effectSheet, errors));
            }
            result.add(source);
        }

        for (Map.Entry<String, List<WorkbookRow>> entry : effectsBySource.entrySet()) {
            if (!definitions.contains(entry.getKey())) {
                for (WorkbookRow row : entry.getValue()) {
                    errors.add(location(EFFECTS_FILE, effectSheet, row.physicalRow(), sourceNameHeader)
                            + ": no matching definition '" + entry.getKey() + "'.");
                }
            }
        }
        return result;
    }

    private static ObjectNode convertEffect(WorkbookRow row, String sheet, List<String> errors) {
        ObjectNode effect = OBJECT_MAPPER.createObjectNode();
        putRequiredText(effect, "type", row, "EffectType", EFFECTS_FILE, sheet, errors);
        ObjectNode selectionRule = effect.putObject("targetSelectionRule");
        putRequiredText(
                selectionRule, "targetSpecification", row, "TargetSpecification", EFFECTS_FILE, sheet, errors);
        putRequiredText(selectionRule, "selectionMethod", row, "SelectionMethod", EFFECTS_FILE, sheet, errors);
        putRequiredText(
                selectionRule, "selectionPattern", row, "SelectionPattern", EFFECTS_FILE, sheet, errors);
        selectionRule.set(
                "unitTypeIdentifiers", stringList(row, "UnitTypeIdentifiers", EFFECTS_FILE, sheet, errors));

        Integer amount = optionalInteger(row, "Amount", EFFECTS_FILE, sheet, errors);
        if (amount == null) {
            effect.putNull("amount");
        } else {
            effect.put("amount", amount);
        }
        String statusEffectIdentifier = optionalText(row, "StatusEffectIdentifier", EFFECTS_FILE, sheet, errors);
        if (statusEffectIdentifier == null) {
            effect.putNull("statusEffectIdentifier");
        } else {
            effect.put("statusEffectIdentifier", statusEffectIdentifier);
        }
        return effect;
    }

    private static ArrayNode convertStatusEffects(List<WorkbookRow> rows, List<String> errors) {
        ArrayNode result = OBJECT_MAPPER.createArrayNode();
        for (WorkbookRow row : rows) {
            ObjectNode statusEffect = OBJECT_MAPPER.createObjectNode();
            putRequiredText(statusEffect, "id", row, "ID", STATUS_EFFECTS_FILE, "StatusEffects", errors);
            putRequiredText(
                    statusEffect, "identifier", row, "Identifier", STATUS_EFFECTS_FILE, "StatusEffects", errors);
            putRequiredText(
                    statusEffect, "displayName", row, "DisplayName", STATUS_EFFECTS_FILE, "StatusEffects", errors);
            putRequiredText(
                    statusEffect, "stackingPolicy", row, "StackingPolicy", STATUS_EFFECTS_FILE, "StatusEffects", errors);
            putRequiredText(
                    statusEffect, "durationType", row, "DurationType", STATUS_EFFECTS_FILE, "StatusEffects", errors);
            Integer duration = optionalInteger(row, "Duration", STATUS_EFFECTS_FILE, "StatusEffects", errors);
            if (duration == null) {
                statusEffect.putNull("duration");
            } else {
                statusEffect.put("duration", duration);
            }
            putRequiredText(
                    statusEffect,
                    "durationRefreshRule",
                    row,
                    "DurationRefreshRule",
                    STATUS_EFFECTS_FILE,
                    "StatusEffects",
                    errors);
            statusEffect.putArray("behaviors");
            result.add(statusEffect);
        }
        return result;
    }

    private static void rejectUnsupportedRows(
            Map<String, Map<String, List<WorkbookRow>>> data, List<String> errors) {
        rejectRows(data, TRIGGERS_FILE, "AbilityTriggers", errors);
        rejectRows(data, TRIGGERS_FILE, "AbilityTriggerConditions", errors);
        rejectRows(data, STATUS_EFFECTS_FILE, "StatusEffectBehaviors", errors);
        rejectRows(data, REFERENCES_FILE, "ReferenceData", errors);
        rejectRows(data, RELATIONSHIPS_FILE, "UnitAttacks", errors);
        rejectRows(data, RELATIONSHIPS_FILE, "UnitSkills", errors);
    }

    private static void rejectRows(
            Map<String, Map<String, List<WorkbookRow>>> data,
            String workbook,
            String sheet,
            List<String> errors) {
        for (WorkbookRow row : rows(data, workbook, sheet)) {
            errors.add(location(workbook, sheet, row.physicalRow(), null)
                    + ": non-empty data in this collection is not supported by the presentation converter.");
        }
    }

    private static ArrayNode stringList(
            WorkbookRow row, String field, String workbook, String sheet, List<String> errors) {
        ArrayNode values = OBJECT_MAPPER.createArrayNode();
        String raw = optionalText(row, field, workbook, sheet, errors);
        if (raw == null) {
            return values;
        }
        for (String part : raw.split(",", -1)) {
            String value = part.trim();
            if (value.isEmpty()) {
                errors.add(location(workbook, sheet, row.physicalRow(), field)
                        + ": contains an empty list item.");
            } else {
                values.add(value);
            }
        }
        return values;
    }

    private static void putRequiredText(
            ObjectNode target,
            String outputField,
            WorkbookRow row,
            String inputField,
            String workbook,
            String sheet,
            List<String> errors) {
        String value = readRequiredText(row, inputField, workbook, sheet, errors);
        if (value != null) {
            target.put(outputField, value);
        }
    }

    private static String readRequiredText(
            WorkbookRow row, String field, String workbook, String sheet, List<String> errors) {
        CellValue cell = row.cells().get(field);
        if (cell == null || cell.type() != CellType.STRING || cell.text().isBlank()) {
            errors.add(location(workbook, sheet, row.physicalRow(), field) + ": expected a nonblank text value.");
            return null;
        }
        return cell.text();
    }

    private static String optionalText(
            WorkbookRow row, String field, String workbook, String sheet, List<String> errors) {
        CellValue cell = row.cells().get(field);
        if (cell == null || (cell.type() == CellType.STRING && cell.text().isBlank())) {
            return null;
        }
        if (cell.type() != CellType.STRING) {
            errors.add(location(workbook, sheet, row.physicalRow(), field) + ": expected a text value.");
            return null;
        }
        return cell.text();
    }

    private static void putRequiredInteger(
            ObjectNode target,
            String outputField,
            WorkbookRow row,
            String inputField,
            String workbook,
            String sheet,
            List<String> errors) {
        Integer value = optionalInteger(row, inputField, workbook, sheet, errors);
        if (value == null) {
            errors.add(location(workbook, sheet, row.physicalRow(), inputField) + ": expected an integer value.");
        } else {
            target.put(outputField, value);
        }
    }

    private static Integer optionalInteger(
            WorkbookRow row, String field, String workbook, String sheet, List<String> errors) {
        CellValue cell = row.cells().get(field);
        if (cell == null || cell.type() == CellType.BLANK
                || (cell.type() == CellType.STRING && cell.text().isBlank())) {
            return null;
        }
        if (cell.type() != CellType.NUMERIC
                || cell.number() != Math.rint(cell.number())
                || cell.number() < Integer.MIN_VALUE
                || cell.number() > Integer.MAX_VALUE) {
            errors.add(location(workbook, sheet, row.physicalRow(), field) + ": expected an integer value.");
            return null;
        }
        return (int) cell.number();
    }

    private static void putRequiredBoolean(
            ObjectNode target,
            String outputField,
            WorkbookRow row,
            String inputField,
            String workbook,
            String sheet,
            List<String> errors) {
        CellValue cell = row.cells().get(inputField);
        if (cell == null || cell.type() != CellType.BOOLEAN) {
            errors.add(location(workbook, sheet, row.physicalRow(), inputField) + ": expected a Boolean value.");
        } else {
            target.put(outputField, cell.booleanValue());
        }
    }

    private static String location(String workbook, String sheet, int row, String field) {
        String location = workbook + " / " + sheet + " / row " + row;
        return field == null ? location : location + " / " + field;
    }

    private static GameDataConversionResult failure(List<String> errors) {
        return new GameDataConversionResult(false, errors);
    }
}

package com.cardchess.data;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameDataValidatorTest {
    private static final List<String> WORKBOOKS = List.of(
            "Definitions.xlsx",
            "Effects.xlsx",
            "AbilityTriggers.xlsx",
            "References.xlsx",
            "Relationships.xlsx",
            "StatusEffects.xlsx");
    private static final Path PROJECT_GAME_DATA = Path.of("game-data");

    @TempDir
    Path tempDir;

    @Test
    void acceptsCommittedWorkbookDataset() throws IOException {
        Map<String, byte[]> sourceWorkbookBytes = snapshotProjectWorkbooks();

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(PROJECT_GAME_DATA);

        assertTrue(result.isValid(), () -> String.join(System.lineSeparator(), result.getErrors()));
        for (String workbookName : WORKBOOKS) {
            assertArrayEquals(
                    sourceWorkbookBytes.get(workbookName),
                    Files.readAllBytes(PROJECT_GAME_DATA.resolve(workbookName)),
                    workbookName + " must remain unchanged after validation");
        }
    }

    @Test
    void reportsMissingWorkbook() throws IOException {
        Path dataset = copyDataset();
        Files.delete(dataset.resolve("StatusEffects.xlsx"));

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertFalse(result.isValid());
        assertErrorContains(result, "StatusEffects.xlsx");
    }

    @Test
    void reportsMissingRequiredSheet() throws IOException {
        Path dataset = copyDataset();
        Path definitions = dataset.resolve("Definitions.xlsx");
        updateWorkbook(definitions, workbook -> {
            workbook.removeSheetAt(workbook.getSheetIndex("Cards"));
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertFalse(result.isValid());
        assertErrorContains(result, "Definitions.xlsx", "Cards");
    }

    @Test
    void reportsMissingRequiredHeader() throws IOException {
        Path dataset = copyDataset();
        Path definitions = dataset.resolve("Definitions.xlsx");
        updateWorkbook(definitions, workbook -> {
            Sheet cards = workbook.getSheet("Cards");
            Row headerRow = cards.getRow(1);
            headerRow.removeCell(headerRow.getCell(4));
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertFalse(result.isValid());
        assertErrorContains(result, "Definitions.xlsx", "Cards", "CardType");
    }

    @Test
    void acceptsRequiredHeadersWithoutDataRows() throws IOException {
        Path dataset = copyDataset();
        for (String workbookName : WORKBOOKS) {
            Path workbookPath = dataset.resolve(workbookName);
            updateWorkbook(workbookPath, workbook -> {
                for (Sheet sheet : workbook) {
                    for (int rowIndex = sheet.getLastRowNum(); rowIndex > 1; rowIndex--) {
                        Row row = sheet.getRow(rowIndex);
                        if (row != null) {
                            sheet.removeRow(row);
                        }
                    }
                }
            });
        }

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertTrue(result.isValid(), () -> String.join(System.lineSeparator(), result.getErrors()));
    }

    @Test
    void reportsBlankIdentityFieldsAcrossDefinitionCollections() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("Cards"), 2, "Identifier").setBlank();
            cellForHeader(workbook.getSheet("Units"), 2, "ID").setBlank();
            cellForHeader(workbook.getSheet("Attacks"), 2, "DisplayName").setBlank();
            cellForHeader(workbook.getSheet("Skills"), 2, "Identifier").setBlank();
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Cards", "row 3", "Identifier");
        assertErrorContains(result, "Definitions.xlsx", "Units", "row 3", "ID");
        assertErrorContains(result, "Definitions.xlsx", "Attacks", "row 3", "DisplayName");
        assertErrorContains(result, "Definitions.xlsx", "Skills", "row 3", "Identifier");
    }

    @Test
    void reportsNonNumericIntegerFieldWithRowAndField() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("Units"), 2, "MaxHealth").setCellValue("unknown");
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Units", "row 3", "MaxHealth");
    }

    @Test
    void reportsFractionalValueForIntegerField() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Effects.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("AttackEffects"), 2, "Amount").setCellValue(1.5);
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "Amount");
    }

    @Test
    void reportsNonBooleanPlayerUnitFieldWithRowAndField() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("Units"), 2, "IsPlayerUnit").setCellValue("true");
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Units", "row 3", "IsPlayerUnit");
    }

    @Test
    void reportsUnknownPopulatedEnumValues() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            Sheet cards = workbook.getSheet("Cards");
            cellForHeader(cards, 2, "CardType").setCellValue("CREATURE");
            cellForHeader(workbook.getSheet("Units"), 2, "MovementPattern").setCellValue("RANDOM");
        });
        updateWorkbook(dataset.resolve("Effects.xlsx"), workbook -> {
            Sheet effects = workbook.getSheet("AttackEffects");
            cellForHeader(effects, 2, "EffectType").setCellValue("STUN");
            cellForHeader(effects, 2, "TargetSpecification").setCellValue("EVERYTHING");
            cellForHeader(effects, 2, "SelectionMethod").setCellValue("MANUAL");
            cellForHeader(effects, 2, "SelectionPattern").setCellValue("FIRST_MATCH");
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Cards", "row 3", "CardType");
        assertErrorContains(result, "Definitions.xlsx", "Units", "row 3", "MovementPattern");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "EffectType");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "TargetSpecification");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "SelectionMethod");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "SelectionPattern");
    }

    @Test
    void reportsDuplicateDefinitionIdsAndIdentifiers() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            Sheet cards = workbook.getSheet("Cards");
            String firstId = cellForHeader(cards, 2, "ID").getStringCellValue();
            String firstIdentifier = cellForHeader(cards, 2, "Identifier").getStringCellValue();
            cellForHeader(cards, 3, "ID").setCellValue(firstId);
            cellForHeader(cards, 3, "Identifier").setCellValue(firstIdentifier);
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Cards", "row 4", "ID");
        assertErrorContains(result, "Definitions.xlsx", "Cards", "row 4", "Identifier");
    }

    @Test
    void reportsUnresolvedCardUnitAndEffectSourceReferences() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("Cards"), 2, "DefinitionIdentifier")
                    .setCellValue("PRES_MISSING_UNIT");
            Sheet units = workbook.getSheet("Units");
            cellForHeader(units, 6, "Attacks").setCellValue("PRES_STRIKE,PRES_MISSING_ATTACK");
            cellForHeader(units, 6, "Skills").setCellValue("PRES_MISSING_SKILL");
            cellForHeader(units, 6, "Ability").setCellValue("PRES_MISSING_ABILITY");
        });
        updateWorkbook(dataset.resolve("Effects.xlsx"), workbook -> {
            Sheet effects = workbook.getSheet("AttackEffects");
            cellForHeader(effects, 2, "SourceID").setCellValue("A999");
            cellForHeader(effects, 2, "AttackName").setCellValue("PRES_MISSING_ATTACK");
            cellForHeader(effects, 2, "UnitTypeIdentifiers").setCellValue("PRES_MISSING_UNIT");
            cellForHeader(effects, 2, "StatusEffectIdentifier").setCellValue("PRES_MISSING_STATUS");
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Cards", "row 3", "DefinitionIdentifier");
        assertErrorContains(result, "Definitions.xlsx", "Units", "row 7", "Attacks");
        assertErrorContains(result, "Definitions.xlsx", "Units", "row 7", "Skills");
        assertErrorContains(result, "Definitions.xlsx", "Units", "row 7", "Ability");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "SourceID");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "AttackName");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "UnitTypeIdentifiers");
        assertErrorContains(result, "Effects.xlsx", "AttackEffects", "row 3", "StatusEffectIdentifier");
    }

    @Test
    void reportsDatasetWithNoPlayerUnit() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("Units"), 2, "IsPlayerUnit").setCellValue(false);
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Units", "IsPlayerUnit");
    }

    @Test
    void reportsDatasetWithMultiplePlayerUnits() throws IOException {
        Path dataset = copyDataset();
        updateWorkbook(dataset.resolve("Definitions.xlsx"), workbook -> {
            cellForHeader(workbook.getSheet("Units"), 3, "IsPlayerUnit").setCellValue(true);
        });

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertErrorContains(result, "Definitions.xlsx", "Units", "IsPlayerUnit");
    }

    @Test
    void reportsMalformedWorkbookWithoutThrowing() throws IOException {
        Path dataset = copyDataset();
        Files.write(
                dataset.resolve("Effects.xlsx"),
                "not a valid workbook".getBytes(StandardCharsets.UTF_8));

        GameDataValidationResult result = new GameDataValidator().validateWorkbooks(dataset);

        assertFalse(result.isValid());
        assertErrorContains(result, "Effects.xlsx");
    }

    private Path copyDataset() throws IOException {
        Path copy = Files.createDirectory(tempDir.resolve("game-data"));
        for (String workbookName : WORKBOOKS) {
            Files.copy(PROJECT_GAME_DATA.resolve(workbookName), copy.resolve(workbookName));
        }
        return copy;
    }

    private static Map<String, byte[]> snapshotProjectWorkbooks() throws IOException {
        Map<String, byte[]> snapshots = new HashMap<>();
        for (String workbookName : WORKBOOKS) {
            snapshots.put(workbookName, Files.readAllBytes(PROJECT_GAME_DATA.resolve(workbookName)));
        }
        return snapshots;
    }

    private static void updateWorkbook(Path workbookPath, Consumer<Workbook> change) throws IOException {
        Path replacement = workbookPath.resolveSibling(workbookPath.getFileName() + ".tmp");
        try (Workbook workbook = WorkbookFactory.create(workbookPath.toFile())) {
            change.accept(workbook);
            try (OutputStream output = Files.newOutputStream(replacement)) {
                workbook.write(output);
            }
        }
        Files.move(replacement, workbookPath, StandardCopyOption.REPLACE_EXISTING);
    }

    private static void assertErrorContains(GameDataValidationResult result, String... fragments) {
        assertTrue(
                result.getErrors().stream()
                        .anyMatch(error -> List.of(fragments).stream().allMatch(error::contains)),
                () -> "Expected an error containing " + List.of(fragments)
                        + " but got: " + result.getErrors());
    }

    private static Cell cellForHeader(Sheet sheet, int dataRowIndex, String headerName) {
        Row headerRow = sheet.getRow(1);
        for (Cell headerCell : headerRow) {
            if (headerName.equals(headerCell.getStringCellValue())) {
                return sheet.getRow(dataRowIndex)
                        .getCell(headerCell.getColumnIndex(), Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            }
        }
        throw new IllegalArgumentException("Missing fixture header: " + headerName);
    }
}

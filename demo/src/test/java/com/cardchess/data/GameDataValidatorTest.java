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
}

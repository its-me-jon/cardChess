package com.cardchess.data;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

final class GameDataTestFixtures {
    static final List<String> WORKBOOK_FILES = List.of(
            "Definitions.xlsx",
            "Effects.xlsx",
            "AbilityTriggers.xlsx",
            "References.xlsx",
            "Relationships.xlsx",
            "StatusEffects.xlsx");
    static final List<String> JSON_FILES = List.of(
            "cards.json",
            "units.json",
            "attacks.json",
            "skills.json",
            "abilities.json",
            "status-effects.json");
    static final Path PROJECT_WORKBOOKS = Path.of("game-data");
    static final String VALID_FIXTURE_HASH = "8ccc4c8237157e9d50d5af15ef27b2b2f6f4a2cc3f9d819c67daf9585fd97fc1";
    static final Map<String, String> FIXTURE_WORKBOOK_HASHES = Map.of(
            "AbilityTriggers.xlsx", "a".repeat(64),
            "Definitions.xlsx", "b".repeat(64),
            "Effects.xlsx", "c".repeat(64),
            "References.xlsx", "d".repeat(64),
            "Relationships.xlsx", "e".repeat(64),
            "StatusEffects.xlsx", "f".repeat(64));

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private GameDataTestFixtures() {
    }

    static Path copyWorkbooks(Path tempDirectory) throws IOException {
        Path copies = Files.createDirectory(tempDirectory.resolve("workbooks"));
        for (String fileName : WORKBOOK_FILES) {
            Files.copy(PROJECT_WORKBOOKS.resolve(fileName), copies.resolve(fileName));
        }
        return copies;
    }

    static void appendAttackEffect(Path workbookPath, int amount) throws IOException {
        try (InputStream input = Files.newInputStream(workbookPath);
                Workbook workbook = WorkbookFactory.create(input)) {
            Sheet sheet = workbook.getSheet("AttackEffects");
            Row header = sheet.getRow(GameDataSchema.HEADER_ROW_INDEX);
            Map<String, Integer> columns = new LinkedHashMap<>();
            DataFormatter formatter = new DataFormatter();
            for (Cell cell : header) {
                columns.put(formatter.formatCellValue(cell), cell.getColumnIndex());
            }

            Row row = sheet.createRow(sheet.getLastRowNum() + 1);
            setCell(row, columns, "SourceID", "A101");
            setCell(row, columns, "AttackName", "PRES_STRIKE");
            setCell(row, columns, "EffectType", "DAMAGE");
            setCell(row, columns, "TargetSpecification", "ENEMY_UNIT");
            setCell(row, columns, "SelectionMethod", "AUTOMATIC");
            setCell(row, columns, "SelectionPattern", "SINGLE_TARGET");
            row.createCell(columns.get("Amount")).setCellValue(amount);

            try (OutputStream output = Files.newOutputStream(workbookPath)) {
                workbook.write(output);
            }
        }
    }

    static void writeRegistryFiles(Path directory, String cardsJson) throws IOException {
        Files.createDirectories(directory);
        Files.writeString(directory.resolve("cards.json"), cardsJson);
        for (String fileName : JSON_FILES.subList(1, JSON_FILES.size())) {
            Files.writeString(directory.resolve(fileName), "[]");
        }
    }

    static void writeManifest(Path directory, String datasetId, String datasetHash) throws IOException {
        Map<String, Object> manifest = new LinkedHashMap<>();
        manifest.put("datasetId", datasetId);
        manifest.put("schemaVersion", "1");
        manifest.put("converterVersion", "1.0.0");
        manifest.put("workbooks", FIXTURE_WORKBOOK_HASHES);
        manifest.put("datasetHash", datasetHash);
        OBJECT_MAPPER.writeValue(directory.resolve("manifest.json").toFile(), manifest);
    }

    static void writeActivePointer(Path gameDataRoot, String datasetId, String datasetHash) throws IOException {
        Files.createDirectories(gameDataRoot);
        Map<String, String> pointer = new LinkedHashMap<>();
        pointer.put("datasetId", datasetId);
        pointer.put("datasetHash", datasetHash);
        OBJECT_MAPPER.writeValue(gameDataRoot.resolve("active-dataset.json").toFile(), pointer);
    }

    static Path seedActiveDataset(Path gameDataRoot, String datasetId, String datasetHash)
            throws IOException {
        Path dataset = gameDataRoot.resolve("datasets").resolve(datasetId).resolve(datasetHash);
        Files.createDirectories(dataset);
        Files.writeString(dataset.resolve("sentinel.txt"), "previous dataset");
        writeActivePointer(gameDataRoot, datasetId, datasetHash);
        return dataset;
    }

    private static void setCell(Row row, Map<String, Integer> columns, String header, String value) {
        row.createCell(columns.get(header)).setCellValue(value);
    }
}
